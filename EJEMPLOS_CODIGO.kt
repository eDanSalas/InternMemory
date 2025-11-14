/* 
 * GUÍA RÁPIDA - MEMORIA INTERNA EN ANDROID
 * =========================================
 * 
 * Este archivo contiene ejemplos de código que puedes copiar y usar
 * directamente en tus proyectos Android.
 */

// ============================================================
// 1. GUARDAR ARCHIVO EN MEMORIA INTERNA
// ============================================================

fun guardarTexto(contexto: Context, nombreArchivo: String, contenido: String) {
    try {
        // Abrir archivo en modo privado
        val fileOutputStream: FileOutputStream = 
            contexto.openFileOutput(nombreArchivo, Context.MODE_PRIVATE)
        
        val outputStreamWriter = OutputStreamWriter(fileOutputStream)
        outputStreamWriter.write(contenido)
        outputStreamWriter.close()
        fileOutputStream.close()
        
        Log.d("Storage", "Archivo guardado exitosamente")
    } catch (e: Exception) {
        Log.e("Storage", "Error al guardar: ${e.message}")
    }
}

// ============================================================
// 2. LEER ARCHIVO DE MEMORIA INTERNA
// ============================================================

fun leerTexto(contexto: Context, nombreArchivo: String): String? {
    return try {
        val fileInputStream: FileInputStream = 
            contexto.openFileInput(nombreArchivo)
        
        val inputStreamReader = InputStreamReader(fileInputStream)
        val bufferedReader = BufferedReader(inputStreamReader)
        
        val contenido = StringBuilder()
        var linea: String?
        
        while (bufferedReader.readLine().also { linea = it } != null) {
            contenido.append(linea).append("\n")
        }
        
        bufferedReader.close()
        inputStreamReader.close()
        fileInputStream.close()
        
        contenido.toString()
    } catch (e: Exception) {
        Log.e("Storage", "Error al leer: ${e.message}")
        null
    }
}

// ============================================================
// 3. LISTAR ARCHIVOS DE MEMORIA INTERNA
// ============================================================

fun listarArchivos(contexto: Context): List<String> {
    return try {
        // Obtener array de nombres de archivos
        val archivos: Array<String> = contexto.fileList()
        archivos.toList()
    } catch (e: Exception) {
        Log.e("Storage", "Error al listar: ${e.message}")
        emptyList()
    }
}

// ============================================================
// 4. OBTENER INFORMACIÓN DETALLADA DE ARCHIVOS
// ============================================================

fun obtenerInfoArchivos(contexto: Context): List<ArchivoInfo> {
    val archivos = contexto.fileList()
    return archivos.map { nombreArchivo ->
        val file = File(contexto.filesDir, nombreArchivo)
        ArchivoInfo(
            nombre = nombreArchivo,
            tamanoBytes = file.length(),
            rutaCompleta = file.absolutePath,
            ultimaModificacion = file.lastModified()
        )
    }
}

data class ArchivoInfo(
    val nombre: String,
    val tamanoBytes: Long,
    val rutaCompleta: String,
    val ultimaModificacion: Long
)

// ============================================================
// 5. ELIMINAR ARCHIVO DE MEMORIA INTERNA
// ============================================================

fun eliminarArchivo(contexto: Context, nombreArchivo: String): Boolean {
    return try {
        val eliminado = contexto.deleteFile(nombreArchivo)
        if (eliminado) {
            Log.d("Storage", "Archivo eliminado exitosamente")
        } else {
            Log.w("Storage", "El archivo no existe o no se pudo eliminar")
        }
        eliminado
    } catch (e: Exception) {
        Log.e("Storage", "Error al eliminar: ${e.message}")
        false
    }
}

// ============================================================
// 6. VERIFICAR SI ARCHIVO EXISTE
// ============================================================

fun existeArchivo(contexto: Context, nombreArchivo: String): Boolean {
    val file = File(contexto.filesDir, nombreArchivo)
    return file.exists()
}

// ============================================================
// 7. GUARDAR ARCHIVO CON MODO APPEND (Añadir al final)
// ============================================================

fun agregarTexto(contexto: Context, nombreArchivo: String, contenido: String) {
    try {
        // MODE_APPEND añade al final del archivo existente
        val fileOutputStream: FileOutputStream = 
            contexto.openFileOutput(nombreArchivo, Context.MODE_APPEND)
        
        val outputStreamWriter = OutputStreamWriter(fileOutputStream)
        outputStreamWriter.write(contenido)
        outputStreamWriter.close()
        fileOutputStream.close()
        
        Log.d("Storage", "Contenido agregado exitosamente")
    } catch (e: Exception) {
        Log.e("Storage", "Error al agregar: ${e.message}")
    }
}

// ============================================================
// 8. CREAR SUBDIRECTORIO EN MEMORIA INTERNA
// ============================================================

fun crearSubdirectorio(contexto: Context, nombreDir: String): File? {
    return try {
        // Crear subdirectorio personalizado
        val dir = File(contexto.filesDir, nombreDir)
        if (!dir.exists()) {
            dir.mkdir()
        }
        dir
    } catch (e: Exception) {
        Log.e("Storage", "Error al crear directorio: ${e.message}")
        null
    }
}

// ============================================================
// 9. GUARDAR OBJETO JSON
// ============================================================

fun guardarJSON(contexto: Context, nombreArchivo: String, json: String) {
    try {
        val fileOutputStream: FileOutputStream = 
            contexto.openFileOutput(nombreArchivo, Context.MODE_PRIVATE)
        
        fileOutputStream.write(json.toByteArray())
        fileOutputStream.close()
        
        Log.d("Storage", "JSON guardado exitosamente")
    } catch (e: Exception) {
        Log.e("Storage", "Error al guardar JSON: ${e.message}")
    }
}

// ============================================================
// 10. LEER OBJETO JSON
// ============================================================

fun leerJSON(contexto: Context, nombreArchivo: String): String? {
    return try {
        val fileInputStream: FileInputStream = contexto.openFileInput(nombreArchivo)
        val size = fileInputStream.available()
        val buffer = ByteArray(size)
        fileInputStream.read(buffer)
        fileInputStream.close()
        
        String(buffer, Charsets.UTF_8)
    } catch (e: Exception) {
        Log.e("Storage", "Error al leer JSON: ${e.message}")
        null
    }
}

// ============================================================
// 11. OBTENER RUTA DEL DIRECTORIO DE ARCHIVOS
// ============================================================

fun obtenerRutaArchivos(contexto: Context): String {
    // Retorna: /data/data/com.tu.paquete/files/
    return contexto.filesDir.absolutePath
}

// ============================================================
// 12. OBTENER RUTA DEL DIRECTORIO DE CACHÉ
// ============================================================

fun obtenerRutaCache(contexto: Context): String {
    // Retorna: /data/data/com.tu.paquete/cache/
    return contexto.cacheDir.absolutePath
}

// ============================================================
// 13. LIMPIAR TODOS LOS ARCHIVOS
// ============================================================

fun limpiarTodosLosArchivos(contexto: Context): Int {
    var eliminados = 0
    try {
        val archivos = contexto.fileList()
        archivos.forEach { nombreArchivo ->
            if (contexto.deleteFile(nombreArchivo)) {
                eliminados++
            }
        }
        Log.d("Storage", "$eliminados archivos eliminados")
    } catch (e: Exception) {
        Log.e("Storage", "Error al limpiar: ${e.message}")
    }
    return eliminados
}

// ============================================================
// 14. COPIAR ARCHIVO
// ============================================================

fun copiarArchivo(contexto: Context, nombreOrigen: String, nombreDestino: String): Boolean {
    return try {
        val contenido = leerTexto(contexto, nombreOrigen)
        if (contenido != null) {
            guardarTexto(contexto, nombreDestino, contenido)
            true
        } else {
            false
        }
    } catch (e: Exception) {
        Log.e("Storage", "Error al copiar: ${e.message}")
        false
    }
}

// ============================================================
// 15. RENOMBRAR ARCHIVO
// ============================================================

fun renombrarArchivo(contexto: Context, nombreViejo: String, nombreNuevo: String): Boolean {
    return try {
        val archivoViejo = File(contexto.filesDir, nombreViejo)
        val archivoNuevo = File(contexto.filesDir, nombreNuevo)
        
        val renombrado = archivoViejo.renameTo(archivoNuevo)
        if (renombrado) {
            Log.d("Storage", "Archivo renombrado exitosamente")
        }
        renombrado
    } catch (e: Exception) {
        Log.e("Storage", "Error al renombrar: ${e.message}")
        false
    }
}

// ============================================================
// EJEMPLO DE USO EN ACTIVIDAD
// ============================================================

class EjemploActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ejemplo 1: Guardar archivo
        guardarTexto(this, "mi_archivo.txt", "Hola, mundo!")
        
        // Ejemplo 2: Leer archivo
        val contenido = leerTexto(this, "mi_archivo.txt")
        Log.d("Contenido", contenido ?: "Archivo no encontrado")
        
        // Ejemplo 3: Listar archivos
        val archivos = listarArchivos(this)
        archivos.forEach { Log.d("Archivo", it) }
        
        // Ejemplo 4: Verificar existencia
        if (existeArchivo(this, "mi_archivo.txt")) {
            Log.d("Storage", "El archivo existe")
        }
        
        // Ejemplo 5: Eliminar archivo
        eliminarArchivo(this, "mi_archivo.txt")
        
        // Ejemplo 6: Obtener ruta
        val ruta = obtenerRutaArchivos(this)
        Log.d("Ruta", ruta)
    }
}

/* ============================================================
 * NOTAS IMPORTANTES:
 * ============================================================
 * 
 * 1. NO SE NECESITAN PERMISOS para usar memoria interna
 * 
 * 2. Los archivos se guardan en: /data/data/tu.paquete/files/
 * 
 * 3. Los archivos son PRIVADOS (solo tu app puede acceder)
 * 
 * 4. Se eliminan automáticamente al desinstalar la app
 * 
 * 5. Siempre usa try-catch para manejar excepciones
 * 
 * 6. Modos disponibles:
 *    - MODE_PRIVATE: Archivo privado (recomendado)
 *    - MODE_APPEND: Añadir al final del archivo
 * 
 * 7. Métodos principales del Context:
 *    - openFileOutput()  : Escribir archivo
 *    - openFileInput()   : Leer archivo
 *    - deleteFile()      : Eliminar archivo
 *    - fileList()        : Listar archivos
 *    - filesDir          : Directorio de archivos
 *    - cacheDir          : Directorio de caché
 * 
 * ============================================================
 */
