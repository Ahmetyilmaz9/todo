package com.yilmazahmet.todo2.views

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import com.yilmazahmet.todo2.databinding.FragmentStartBinding



class StartFragment : Fragment() {
    private var _binding: FragmentStartBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentStartBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.login.setOnClickListener { it ->
            val action = StartFragmentDirections.actionStartFragmentToLoginFragment()
            Navigation.findNavController(it).navigate(action)
        }
        binding.register1.setOnClickListener { it ->
            val action = StartFragmentDirections.actionStartFragmentToRegisterFragment()
            Navigation.findNavController(it).navigate(action)
        }
    }

}