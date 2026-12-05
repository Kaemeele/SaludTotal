package org.example

import java.time.LocalDateTime

data class Paciente(
    val nombre: String,
    val tipoPaciente: TipoPaciente
)

data class Atencion(
    val codigo: String,
    val paciente: Paciente,
    val fechaHoraIngreso: LocalDateTime,
    val tipoBox: TipoBox,
    val conCirugia: Boolean = false
)

data class Ticket(
    val codigo: String,
    val tipoBox: TipoBox,
    val tiempoMinutos: Int,
    val montoPagado: Double,
    val paciente: Paciente,
    val conCirugia: Boolean = false
)

open class Box(val numero: Int, val tipoBox: TipoBox) {
    var estado: EstadoBox = EstadoBox.Libre
    var atencionActual: Atencion? = null

    open fun calcularSubtotal(atencion: Atencion, minutos: Int): Double {
        return 0.0
    }

    fun obtenerDescripcionEstado(): String {
        return when (val e = estado) {
            is EstadoBox.Libre -> "El box está libre"
            is EstadoBox.Ocupado -> "Ocupado por atención: ${e.codigoAtencion}"
            is EstadoBox.EnProceso -> "En proceso: ${e.motivo}"
            is EstadoBox.FueraDeServicio -> "Fuera de servicio: ${e.motivo}"
        }
    }
}

class BoxGeneral(numero: Int) : Box(numero, TipoBox.General) {
    override fun calcularSubtotal(atencion: Atencion, minutos: Int): Double {
        var tiempo = minutos.toDouble()
        if (atencion.paciente.tipoPaciente == TipoPaciente.Isapre) {
            tiempo *= 0.8
        }
        return (8000.0 * tiempo) / 60.0
    }
}

class BoxEspecialidad(numero: Int) : Box(numero, TipoBox.Especialidad) {
    override fun calcularSubtotal(atencion: Atencion, minutos: Int): Double {
        if (minutos < 15) return 0.0
        return (15000.0 * minutos) / 60.0
    }
}

class BoxUrgencia(numero: Int) : Box(numero, TipoBox.Urgencia) {
    override fun calcularSubtotal(atencion: Atencion, minutos: Int): Double {
        var subtotal = (25000.0 * minutos) / 60.0
        if (atencion.conCirugia) {
            subtotal *= 1.3
        }
        return subtotal
    }
}
