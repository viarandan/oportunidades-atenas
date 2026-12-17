package cl.duoc.oportunidades_atenas.data

import cl.duoc.oportunidades_atenas.model.QrResult

class QrRepository {
    fun processQrContent(content: String): QrResult {
        // Se quitan los espacios de sobra; aquí también se podría guardar en la BD
        return QrResult(content.trim())
    }
}
