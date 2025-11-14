package com.example.memoriasexample

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * MainActivity - Ejemplo completo de uso de Memoria Interna en Android
 * 
 * IMPORTANTE: La memoria interna NO requiere permisos especiales en el AndroidManifest.xml
 * porque los archivos son privados y solo accesibles por esta aplicación.
 * 
 * Características de la Memoria Interna:
 * - Los archivos son privados por defecto
 * - Se eliminan automáticamente cuando se desinstala la app
 * - Siempre disponible (no depende de tarjeta SD)
 * - Ubicación: /data/data/nombre.paquete.app/files/
 */
class MainActivity : AppCompatActivity() {

    // Referencias a los elementos de la UI
    private lateinit var etNombreArchivo: TextInputEditText
    private lateinit var etContenido: TextInputEditText
    private lateinit var etNombreLeer: TextInputEditText
    private lateinit var btnGuardar: Button
    private lateinit var btnLeer: Button
    private lateinit var btnListarArchivos: Button
    private lateinit var btnEliminar: Button
    private lateinit var tvContenidoLeido: TextView
    private lateinit var tvListaArchivos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        inicializarVistas()

        // Configurar listeners de botones
        configurarListeners()

        // Mostrar la ruta donde se guardan los archivos (información útil)
        mostrarRutaAlmacenamiento()
    }

    /**
     * Inicializa todas las vistas de la interfaz
     */
    private fun inicializarVistas() {
        etNombreArchivo = findViewById(R.id.etNombreArchivo)
        etContenido = findViewById(R.id.etContenido)
        etNombreLeer = findViewById(R.id.etNombreLeer)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnLeer = findViewById(R.id.btnLeer)
        btnListarArchivos = findViewById(R.id.btnListarArchivos)
        btnEliminar = findViewById(R.id.btnEliminar)
        tvContenidoLeido = findViewById(R.id.tvContenidoLeido)
        tvListaArchivos = findViewById(R.id.tvListaArchivos)
    }

    /**
     * Configura los listeners para todos los botones
     */
    private fun configurarListeners() {
        btnGuardar.setOnClickListener { guardarArchivo() }
        btnLeer.setOnClickListener { leerArchivo() }
        btnListarArchivos.setOnClickListener { listarArchivos() }
        btnEliminar.setOnClickListener { eliminarArchivo() }
    }

    /**
     * Muestra la ruta donde se guardan los archivos en memoria interna
     * Esta ruta es: /data/data/com.example.memoriasexample/files/
     */
    private fun mostrarRutaAlmacenamiento() {
        val ruta = filesDir.absolutePath
        Toast.makeText(this, getString(R.string.info_ruta, ruta), Toast.LENGTH_LONG).show()
    }

    /**
     * MÉTODO 1: Guardar archivo en memoria interna
     * 
     * Usa FileOutputStream para escribir datos en un archivo.
     * El archivo se crea en: /data/data/com.example.memoriasexample/files/
     * 
     * NO SE NECESITAN PERMISOS porque es almacenamiento privado de la app
     */
    private fun guardarArchivo() {
        val nombreArchivo = etNombreArchivo.text.toString().trim()
        val contenido = etContenido.text.toString()

        // Validar que los campos no estén vacíos
        if (nombreArchivo.isEmpty()) {
            Toast.makeText(this, R.string.error_nombre_vacio, Toast.LENGTH_SHORT).show()
            return
        }

        if (contenido.isEmpty()) {
            Toast.makeText(this, R.string.error_contenido_vacio, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Método 1: Usando openFileOutput (recomendado para memoria interna)
            // MODE_PRIVATE: El archivo es privado y solo accesible por esta app
            val fileOutputStream: FileOutputStream = openFileOutput(nombreArchivo, MODE_PRIVATE)
            val outputStreamWriter = OutputStreamWriter(fileOutputStream)
            
            // Escribir el contenido
            outputStreamWriter.write(contenido)
            outputStreamWriter.close()
            fileOutputStream.close()

            // Mensaje de éxito
            Toast.makeText(this, R.string.exito_guardar, Toast.LENGTH_SHORT).show()
            
            // Limpiar campos
            etNombreArchivo.text?.clear()
            etContenido.text?.clear()

            // Actualizar lista de archivos
            listarArchivos()

        } catch (e: Exception) {
            // Manejo de errores
            Toast.makeText(this, "${getString(R.string.error_guardar)}: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    /**
     * MÉTODO 2: Leer archivo de memoria interna
     * 
     * Usa FileInputStream para leer el contenido de un archivo.
     * Lee archivos de: /data/data/com.example.memoriasexample/files/
     * 
     * NO SE NECESITAN PERMISOS porque es almacenamiento privado de la app
     */
    private fun leerArchivo() {
        val nombreArchivo = etNombreLeer.text.toString().trim()

        // Validar que el nombre no esté vacío
        if (nombreArchivo.isEmpty()) {
            Toast.makeText(this, R.string.error_nombre_vacio, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Método 1: Usando openFileInput (recomendado para memoria interna)
            val fileInputStream: FileInputStream = openFileInput(nombreArchivo)
            val inputStreamReader = InputStreamReader(fileInputStream)
            val bufferedReader = BufferedReader(inputStreamReader)
            
            // Leer todo el contenido
            val contenido = StringBuilder()
            var linea: String?
            
            while (bufferedReader.readLine().also { linea = it } != null) {
                contenido.append(linea)
                contenido.append("\n")
            }
            
            // Cerrar streams
            bufferedReader.close()
            inputStreamReader.close()
            fileInputStream.close()

            // Mostrar contenido en el TextView
            tvContenidoLeido.text = contenido.toString()

        } catch (e: Exception) {
            // Manejo de errores (archivo no existe o error de lectura)
            Toast.makeText(this, getString(R.string.error_leer), Toast.LENGTH_SHORT).show()
            tvContenidoLeido.text = getString(R.string.contenido_vacio)
            e.printStackTrace()
        }
    }

    /**
     * MÉTODO 3: Listar todos los archivos en memoria interna
     * 
     * Usa fileList() para obtener un array con los nombres de todos los archivos
     * almacenados en el directorio de memoria interna de la app.
     */
    private fun listarArchivos() {
        try {
            // Obtener lista de archivos en memoria interna
            val archivos: Array<String> = fileList()

            if (archivos.isEmpty()) {
                tvListaArchivos.text = getString(R.string.lista_vacia)
            } else {
                // Construir lista con información de cada archivo
                val listaTexto = StringBuilder()
                listaTexto.append("Total de archivos: ${archivos.size}\n\n")
                
                archivos.forEachIndexed { index, nombreArchivo ->
                    // Obtener información adicional del archivo
                    val file = File(filesDir, nombreArchivo)
                    val tamano = file.length() // tamaño en bytes
                    
                    listaTexto.append("${index + 1}. $nombreArchivo\n")
                    listaTexto.append("   Tamaño: $tamano bytes\n")
                    listaTexto.append("   Ruta: ${file.absolutePath}\n\n")
                }
                
                tvListaArchivos.text = listaTexto.toString()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Error al listar archivos: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    /**
     * MÉTODO 4: Eliminar archivo de memoria interna
     * 
     * Usa deleteFile() para eliminar un archivo específico
     * del almacenamiento interno de la app.
     */
    private fun eliminarArchivo() {
        val nombreArchivo = etNombreLeer.text.toString().trim()

        // Validar que el nombre no esté vacío
        if (nombreArchivo.isEmpty()) {
            Toast.makeText(this, R.string.error_nombre_vacio, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Eliminar el archivo
            val eliminado: Boolean = deleteFile(nombreArchivo)

            if (eliminado) {
                Toast.makeText(this, R.string.exito_eliminar, Toast.LENGTH_SHORT).show()
                tvContenidoLeido.text = getString(R.string.contenido_vacio)
                etNombreLeer.text?.clear()
                
                // Actualizar lista de archivos
                listarArchivos()
            } else {
                Toast.makeText(this, R.string.error_eliminar, Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }

    /**
     * MÉTODOS ADICIONALES DE UTILIDAD
     * 
     * Android proporciona varios métodos para trabajar con memoria interna:
     * 
     * 1. filesDir - Retorna el directorio de archivos: /data/data/paquete/files/
     * 2. cacheDir - Retorna el directorio de caché: /data/data/paquete/cache/
     * 3. getDir(name, mode) - Crea/obtiene un subdirectorio personalizado
     * 4. fileList() - Lista todos los archivos en filesDir
     * 5. deleteFile(name) - Elimina un archivo específico
     * 6. openFileInput(name) - Abre un archivo para lectura
     * 7. openFileOutput(name, mode) - Abre un archivo para escritura
     * 
     * MODOS DE APERTURA:
     * - MODE_PRIVATE: Solo la app puede acceder (recomendado)
     * - MODE_APPEND: Añade al final del archivo existente
     * 
     * NOTA IMPORTANTE:
     * Los archivos en memoria interna se eliminan automáticamente cuando
     * el usuario desinstala la aplicación.
     */
}