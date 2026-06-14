package com.uth.pulpefacil.activities

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.uth.pulpefacil.R
import com.uth.pulpefacil.dao.ProductDAO
import com.uth.pulpefacil.model.Product
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.google.android.material.floatingactionbutton.FloatingActionButton

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var imgDetailProduct: ImageView
    private lateinit var etDetailName: EditText
    private lateinit var etDetailPrice: EditText
    private lateinit var etDetailStock: EditText
    private lateinit var etDetailBarcode: EditText
    private lateinit var btnUpdateProduct: Button
    private lateinit var btnDeleteProduct: Button
    private lateinit var btnCapturePhoto: FloatingActionButton
    private lateinit var btnSelectGallery: FloatingActionButton
    private lateinit var btnStockIn: Button
    private lateinit var btnStockOut: Button
    private lateinit var btnViewHistory: Button
    
    private var currentProduct: Product? = null
    private var encodedImage: String? = null
    private var currentPhotoPath: String? = null
    private val productDAO by lazy { ProductDAO(this) }
    private val movementDAO by lazy { com.uth.pulpefacil.dao.MovementDAO(this) }

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                val bitmap = BitmapFactory.decodeFile(path)
                bitmap?.let {
                    imgDetailProduct.setImageBitmap(it)
                    encodedImage = encodeImage(it)
                }
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            imageUri?.let { uri ->
                val bitmap = uriToBitmap(uri)
                bitmap?.let {
                    imgDetailProduct.setImageBitmap(it)
                    encodedImage = encodeImage(it)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        imgDetailProduct = findViewById(R.id.imgDetailProduct)
        etDetailName = findViewById(R.id.etDetailName)
        etDetailPrice = findViewById(R.id.etDetailPrice)
        etDetailStock = findViewById(R.id.etDetailStock)
        etDetailBarcode = findViewById(R.id.etDetailBarcode)
        btnUpdateProduct = findViewById(R.id.btnUpdateProduct)
        btnDeleteProduct = findViewById(R.id.btnDeleteProduct)
        btnCapturePhoto = findViewById(R.id.btnDetailCapturePhoto)
        btnSelectGallery = findViewById(R.id.btnDetailSelectGallery)
        btnStockIn = findViewById(R.id.btnStockIn)
        btnStockOut = findViewById(R.id.btnStockOut)
        btnViewHistory = findViewById(R.id.btnViewHistory)

        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        if (productId != -1) {
            loadProductData(productId)
        }

        btnCapturePhoto.setOnClickListener {
            dispatchTakePictureIntent()
        }

        btnSelectGallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryLauncher.launch(intent)
        }

        btnUpdateProduct.setOnClickListener {
            updateProduct()
        }

        btnDeleteProduct.setOnClickListener {
            confirmDelete()
        }

        btnStockIn.setOnClickListener {
            showMovementDialog("IN")
        }

        btnStockOut.setOnClickListener {
            showMovementDialog("OUT")
        }

        btnViewHistory.setOnClickListener {
            val intent = Intent(this, MovementHistoryActivity::class.java)
            intent.putExtra("PRODUCT_ID", currentProduct?.id)
            startActivity(intent)
        }
    }

    private fun showMovementDialog(type: String) {
        val title = if (type == "IN") "Entrada de Inventario" else "Salida de Inventario"
        val builder = AlertDialog.Builder(this)
        val input = EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "Cantidad"
        
        builder.setTitle(title)
            .setView(input)
            .setPositiveButton("Registrar") { _, _ ->
                val qty = input.text.toString().toIntOrNull()
                if (qty != null && qty > 0) {
                    if (type == "OUT" && qty > (currentProduct?.stock ?: 0)) {
                        Toast.makeText(this, "No hay suficiente stock. Disponible: ${currentProduct?.stock}", Toast.LENGTH_LONG).show()
                    } else {
                        registerMovement(type, qty)
                    }
                } else {
                    Toast.makeText(this, "Ingrese una cantidad válida", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun registerMovement(type: String, qty: Int) {
        currentProduct?.id?.let { id ->
            val movement = com.uth.pulpefacil.model.Movement(
                productId = id,
                qty = qty,
                type = type,
                date = "" // La fecha se asigna en el DAO
            )
            val result = movementDAO.insertMovement(movement)
            if (result > -1) {
                Toast.makeText(this, "Movimiento registrado", Toast.LENGTH_SHORT).show()
                loadProductData(id) // Recargar para actualizar el stock en la vista
            } else {
                Toast.makeText(this, "Error al registrar movimiento", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun dispatchTakePictureIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: Exception) {
            null
        }
        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                it
            )
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
            cameraLauncher.launch(intent)
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun loadProductData(id: Int) {
        currentProduct = productDAO.getProductById(id)

        currentProduct?.let {
            etDetailName.setText(it.name)
            etDetailPrice.setText(it.price.toString())
            etDetailStock.setText(it.stock.toString())
            etDetailBarcode.setText(it.barcode ?: "")
            encodedImage = it.image 

            if (!it.image.isNullOrEmpty()) {
                try {
                    val imageBytes = Base64.decode(it.image, Base64.DEFAULT)
                    val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    imgDetailProduct.setImageBitmap(decodedImage)
                } catch (e: Exception) {
                    imgDetailProduct.setImageResource(android.R.drawable.ic_menu_report_image)
                }
            } else {
                imgDetailProduct.setImageResource(android.R.drawable.ic_menu_report_image)
            }
        }
    }

    private fun updateProduct() {
        val name = etDetailName.text.toString().trim()
        val priceStr = etDetailPrice.text.toString().trim()
        val stockStr = etDetailStock.text.toString().trim()
        val barcode = etDetailBarcode.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val stock = stockStr.toIntOrNull() ?: 0

        currentProduct?.let {
            if (barcode.isNotEmpty() && productDAO.isBarcodeExists(barcode, it.id)) {
                Toast.makeText(this, "El código de barras ya existe", Toast.LENGTH_SHORT).show()
                return
            }

            val updatedProduct = it.copy(
                name = name,
                price = price,
                stock = stock,
                image = encodedImage,
                barcode = if (barcode.isEmpty()) null else barcode
            )

            val result = productDAO.updateProduct(updatedProduct)
            if (result > 0) {
                Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Producto")
            .setMessage("¿Estás seguro de que deseas eliminar este producto?")
            .setPositiveButton("Eliminar") { _, _ ->
                deleteProduct()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteProduct() {
        currentProduct?.id?.let { id ->
            val result = productDAO.deleteProductLogical(id)
            if (result > 0) {
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun encodeImage(bitmap: Bitmap): String {
        // Redimensionar para evitar que la fila sea demasiado pesada para SQLite (CursorWindow)
        val maxSize = 800
        val width = bitmap.width
        val height = bitmap.height
        
        val (finalWidth, finalHeight) = if (width > height) {
            val ratio = width.toFloat() / height.toFloat()
            maxSize to (maxSize / ratio).toInt()
        } else {
            val ratio = height.toFloat() / width.toFloat()
            (maxSize / ratio).toInt() to maxSize
        }

        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true)
        val outputStream = ByteArrayOutputStream()
        // JPEG al 80% mantiene muy buena calidad y reduce drásticamente el peso
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val bytes = outputStream.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
