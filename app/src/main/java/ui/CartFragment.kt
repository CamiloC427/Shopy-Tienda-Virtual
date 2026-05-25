package com.example.shopy.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.shopy.databinding.FragmentCartBinding
import com.example.shopy.viewmodel.CartViewModel
import kotlinx.coroutines.launch

class CartFragment : Fragment() {
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CartViewModel by viewModels()
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentCartBinding.inflate(inflater, container, false)
        .also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CartAdapter(
            onIncrease = { viewModel.updateQuantity(it.id, it.quantity + 1) },
            onDecrease = { viewModel.updateQuantity(it.id, it.quantity - 1) },
            onDelete = { viewModel.removeItem(it.id) }
        )
        binding.rvCart.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cartItems.collect { items ->
                adapter.submitList(items)
                binding.tvEmpty.isVisible = items.isEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.total.collect { total ->
                binding.tvTotal.text = "Total: ${"%.0f".format(total)} COP"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}