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
import com.yilmazahmet.todo2.databinding.FragmentAccountBinding
import com.yilmazahmet.todo2.R


class AccountFragment : Fragment() {
    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!
    private lateinit var  auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.logoutUser.text ="Hello ${auth.currentUser?.displayName.toString()} \n ${auth.currentUser?.email.toString()}"
        binding.bottomNav.menu.findItem(R.id.nav_account).isChecked = true
        binding.logout.setOnClickListener { LogOutView ->
            auth.signOut()

            Toast.makeText(requireContext(), "Çıkış yapıldı", Toast.LENGTH_SHORT).show()

            val action = AccountFragmentDirections.actionAccountFragmentToStartFragment()
            Navigation.findNavController(view).navigate(action)
        }
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId){
                R.id.nav_home ->{
                    binding.bottomNav.menu.findItem(R.id.nav_home).isChecked = true
                    val aciton = AccountFragmentDirections.actionAccountFragmentToHomeFragment(auth.currentUser?.uid.toString())
                    Navigation.findNavController(view).navigate(aciton)
                    true
                }
                R.id.nav_account ->{
                    binding.bottomNav.menu.findItem(R.id.nav_account).isChecked = true
                    Toast.makeText(requireContext(),"Account sayfasındasınız",Toast.LENGTH_LONG).show()
                    true
                }
                else ->  false
            }
        }
    }
}