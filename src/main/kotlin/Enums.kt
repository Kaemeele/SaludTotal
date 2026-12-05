package org.example

sealed class EstadoBox {
    object Libre : EstadoBox()
    data class Ocupado(val codigoAtencion: String) : EstadoBox()
    data class EnProceso(val motivo: String) : EstadoBox()
    data class FueraDeServicio(val motivo: String) : EstadoBox()
}

enum class TipoPaciente {
    Particular, Isapre, Fonasa
}

enum class TipoBox {
    General, Especialidad, Urgencia
}
