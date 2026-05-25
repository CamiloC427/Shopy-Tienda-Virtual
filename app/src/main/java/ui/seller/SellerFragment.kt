package com.example.shopy.ui.seller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shopy.data.model.Product
import com.example.shopy.databinding.FragmentSellerBinding
import com.example.shopy.viewmodel.ProductState
import com.example.shopy.viewmodel.ProductViewModel
import com.google.firebase.auth.FirebaseAuth

class SellerFragment : Fragment() {

    private var _binding: FragmentSellerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: SellerProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSellerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sellerId = auth.currentUser?.uid ?: ""

        adapter = SellerProductAdapter(emptyList()) { product ->
            viewModel.deleteProduct(product.id)
        }
        binding.rvSellerProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSellerProducts.adapter = adapter

        viewModel.loadProductsBySeller(sellerId)

        viewModel.products.observe(viewLifecycleOwner) { products ->
            adapter.updateProducts(products)
        }

        viewModel.productState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ProductState.Loading ->
                    binding.btnSaveProduct.isEnabled = false
                is ProductState.Success -> {
                    binding.btnSaveProduct.isEnabled = true
                    limpiarFormulario()
                    Toast.makeText(requireContext(), "Producto guardado ✓", Toast.LENGTH_SHORT).show()
                }
                is ProductState.Error -> {
                    binding.btnSaveProduct.isEnabled = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.btnSaveProduct.setOnClickListener {
            val name = binding.etProductName.text.toString().trim()
            val description = binding.etProductDescription.text.toString().trim()
            val price = binding.etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
            val stock = binding.etProductStock.text.toString().toIntOrNull() ?: 0
            val category = binding.etProductCategory.text.toString().trim()

            if (name.isEmpty()) {
                binding.etProductName.error = "El nombre es obligatorio"
                return@setOnClickListener
            }
            if (price == 0.0) {
                binding.etProductPrice.error = "Ingresa un precio válido"
                return@setOnClickListener
            }

            val product = Product(
                name = name,
                description = description,
                price = price,
                stock = stock,
                category = category,
                isActive = true,
                sellerId = sellerId
            )
            viewModel.createProduct(product)
        }
    }

    private fun limpiarFormulario() {
        binding.etProductName.text?.clear()
        binding.etProductDescription.text?.clear()
        binding.etProductPrice.text?.clear()
        binding.etProductStock.text?.clear()
        binding.etProductCategory.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}