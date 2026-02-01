package com.yilmazahmet.todo2.views

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.Navigation
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.yilmazahmet.todo2.databinding.FragmentRegisterBinding


class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private var auth = Firebase.auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.register.setOnClickListener { it ->
            binding.loading.visibility = View.VISIBLE
            register(it)
        }
    }

    fun register(view: View){
        val email = binding.email.text.toString().trim()
        val password = binding.password.text.toString().trim()
        val name = binding.name.text.toString().trim()
        if(email.isNotEmpty() && password.isNotEmpty() && name.isNotEmpty()){
            auth.createUserWithEmailAndPassword(email,password).addOnSuccessListener { result ->
                val user = result.user
                val profileUpdates = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                user?.updateProfile(profileUpdates)?.addOnSuccessListener {
                    val aciton = RegisterFragmentDirections.actionRegisterFragmentToStartFragment()
                    Navigation.findNavController(view).navigate(aciton)
                }?.addOnFailureListener { exception ->
                    Toast.makeText(requireContext(),exception.localizedMessage, Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener { exception ->
                Toast.makeText(requireContext(),exception.localizedMessage, Toast.LENGTH_LONG).show()
            }
        }

    }
}