package cl.duoc.oportunidades_atenas.ui.qr

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import cl.duoc.oportunidades_atenas.data.QrRepository
import cl.duoc.oportunidades_atenas.data.Sesion
import cl.duoc.oportunidades_atenas.model.QrResult

class QrViewModel : ViewModel() {
    private val repository = QrRepository()

    private val _qrResult = MutableLiveData<QrResult?>()
    val qrResult: LiveData<QrResult?> = _qrResult

    fun onQrDetected(content: String) {
        _qrResult.value = repository.processQrContent(content)
    }

    fun clearResult() {
        _qrResult.value = null
    }

    // Deja el texto del QR en la sesión para que el formulario lo use como fuente
    fun usarEnNuevaOportunidad() {
        Sesion.qrLeido = _qrResult.value?.content ?: ""
        Sesion.oportunidadSeleccionada = 0          // 0 = nueva
    }
}
