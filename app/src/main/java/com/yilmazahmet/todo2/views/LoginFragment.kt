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
import com.google.firebase.auth.auth
import com.yilmazahmet.todo2.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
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
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentUser = auth.currentUser
        if(currentUser != null){
            val action = LoginFragmentDirections.actionLoginFragmentToHomeFragment(currentUser.uid)
            Navigation.findNavController(view).navigate(action)
        }else{
            binding.button.setOnClickListener { it ->
                binding.loading.visibility = View.VISIBLE
                val email = binding.editTextTextEmailAddress.text.toString().trim()
                val password = binding.editTextTextPassword.text.toString().trim()
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    auth.signInWithEmailAndPassword(email, password).addOnSuccessListener { result ->
                        val user = result.user
                        val action = LoginFragmentDirections.actionLoginFragmentToHomeFragment(user!!.uid)
                        Navigation.findNavController(view).navigate(action)
                    }.addOnFailureListener { excepiton ->
                        Toast.makeText(requireContext(), excepiton.localizedMessage, Toast.LENGTH_LONG).show()
                    }
                }else{
                    Toast.makeText(requireContext(),"Enter email and password", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}