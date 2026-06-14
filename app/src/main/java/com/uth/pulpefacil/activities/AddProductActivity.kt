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

class AddProductActivity : AppCompatActivity() {

    private lateinit var ivProductPreview: ImageView
    private lateinit var etProductName: EditText
    private lateinit var etProductPrice: EditText
    private lateinit var etProductStock: EditText
    private lateinit var etProductBarcode: EditText
    private var encodedImage: String? = null
    private var currentPhotoPath: String? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                val bitmap = BitmapFactory.decodeFile(path)
                bitmap?.let {
                    ivProductPreview.setImageBitmap(it)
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
                    ivProductPreview.setImageBitmap(it)
                    encodedImage = encodeImage(it)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        ivProductPreview = findViewById(R.id.ivProductPreview)
        etProductName = findViewById(R.id.etProductName)
        etProductPrice = findViewById(R.id.etProductPrice)
        etProductStock = findViewById(R.id.etProductStock)
        etProductBarcode = findViewById(R.id.etProductBarcode)

        val btnCapturePhoto = findViewById<Button>(R.id.btnCapturePhoto)
        val btnSelectGallery = findViewById<Button>(R.id.btnSelectGallery)
        val btnSaveProduct = findViewById<Button>(R.id.btnSaveProduct)

        btnCapturePhoto.setOnClickListener {
            dispatchTakePictureIntent()
        }

        btnSelectGallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryLauncher.launch(intent)
        }

        btnSaveProduct.setOnClickListener {
            saveProduct()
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

    private fun saveProduct() {
        val name = etProductName.text.toString().trim()
        val priceStr = etProductPrice.text.toString().trim()
        val stockStr = etProductStock.text.toString().trim()
        val barcode = etProductBarcode.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Nombre, Precio y Stock son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val stock = stockStr.toIntOrNull() ?: 0
        
        val productDAO = ProductDAO(this)

        if (barcode.isNotEmpty() && productDAO.isBarcodeExists(barcode)) {
            Toast.makeText(this, "El código de barras ya existe", Toast.LENGTH_SHORT).show()
            return
        }

        val finalImage = encodedImage ?: "" 

        val product = Product(
            name = name,
            price = price,
            stock = stock,
            image = finalImage,
            barcode = if (barcode.isEmpty()) null else barcode
        )

        val result = productDAO.insertProduct(product)

        if (result > -1) {
            Toast.makeText(this, "Producto guardado con éxito", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error al guardar producto", Toast.LENGTH_SHORT).show()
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
