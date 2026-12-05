package org.example

import kotlinx.coroutines.delay
import java.time.LocalDateTime

class SistemaSaludTotal {

    val boxes = arrayOf(
        BoxGeneral(1), BoxGeneral(2), BoxGeneral(3), BoxGeneral(4),
        BoxEspecialidad(5), BoxEspecialidad(6), BoxEspecialidad(7),
        BoxUrgencia(8), BoxUrgencia(9), BoxUrgencia(10)
    )
    
    val historialTickets = mutableListOf<Ticket>()

    private fun validarCodigo(codigo: String): Boolean {
        return codigo.matches(Regex("^[a-zA-Z]{2}\\d{2}[a-zA-Z]{2}$"))
    }

    suspend fun registrarEntrada(
        codigo: String,
        nombre: String,
        tipoPaciente: TipoPaciente,
        tipoBox: TipoBox,
        conCirugia: Boolean = false
    ) {
        if (!validarCodigo(codigo)) {
            println("Error: Código de atención inválido ($codigo).")
            return
        }

        val boxLibre = boxes.firstOrNull { it.tipoBox == tipoBox && it.estado is EstadoBox.Libre }
            ?: boxes.firstOrNull { it.estado is EstadoBox.Libre }

        if (boxLibre == null) {
            println("Error: Sistema sin capacidad. No hay boxes libres.")
            return
        }

        boxLibre.estado = EstadoBox.EnProceso("Registrando entrada")
        println("Registrando entrada para el box ${boxLibre.numero}. Procesando con sensor...")
        
        delay(3000)

        val paciente = Paciente(nombre, tipoPaciente)
        val atencion = Atencion(codigo, paciente, LocalDateTime.now(), tipoBox, conCirugia)

        boxLibre.atencionActual = atencion
        boxLibre.estado = EstadoBox.Ocupado(codigo)
        println("Operación completada. Paciente $nombre asignado al box ${boxLibre.numero}.")
    }

    suspend fun registrarSalida(codigo: String, minutosUsados: Int) {
        val box = boxes.firstOrNull { it.atencionActual?.codigo == codigo }
        if (box == null) {
            println("Error: Box no encontrado para el código $codigo.")
            return
        }

        val atencion = box.atencionActual!!
        
        box.estado = EstadoBox.EnProceso("Calculando tarifa")
        println("Calculando tarifa para el código $codigo. Procesando...")

        delay(6500)

        try {
            val tarifa = calcularTarifaFinal(box, atencion, minutosUsados)
            val ticket = Ticket(
                atencion.codigo,
                atencion.tipoBox,
                minutosUsados,
                tarifa,
                atencion.paciente,
                atencion.conCirugia
            )
            historialTickets.add(ticket)

            box.atencionActual = null
            box.estado = EstadoBox.Libre

            val detalleCirugia = if (atencion.tipoBox == TipoBox.Urgencia) {
                if (atencion.conCirugia) " (con cirugía)" else " (sin cirugía)"
            } else ""
            println("Salida completada. Ticket emitido para código $codigo$detalleCirugia. Total a pagar: $${"%.0f".format(tarifa)}.")
        } catch (e: IllegalArgumentException) {
            println("Error procesando salida: ${e.message}")
            box.estado = EstadoBox.Ocupado(codigo)
        } catch (e: Exception) {
            println("Error inesperado: ${e.message}")
            box.estado = EstadoBox.Ocupado(codigo)
        }
    }

    private fun calcularTarifaFinal(box: Box, atencion: Atencion, minutos: Int): Double {
        val subtotal = box.calcularSubtotal(atencion, minutos)
        
        if (subtotal <= 0.0 && !(box is BoxEspecialidad && minutos < 15)) {
            throw IllegalArgumentException("Resultado de tarifa inválido ($subtotal).")
        }

        var totalConIva = subtotal * 1.19

        if (atencion.paciente.tipoPaciente == TipoPaciente.Fonasa) {
            totalConIva *= 0.5
        }

        return totalConIva
    }

    fun mostrarReporteCierre() {
        println("=== REPORTE DE CIERRE DE TURNO ===")
        historialTickets.forEachIndexed { index, ticket ->
            val detalleCirugia = if (ticket.tipoBox == TipoBox.Urgencia) {
                if (ticket.conCirugia) " (con cirugía)" else " (sin cirugía)"
            } else ""
            println("Ticket #${index + 1} | Box: ${ticket.tipoBox}$detalleCirugia | Código: ${ticket.codigo} | Tiempo: ${ticket.tiempoMinutos} min | Monto: $${"%.0f".format(ticket.montoPagado)}")
        }

        val totalRecaudado = historialTickets.sumOf { it.montoPagado }
        val boxesAtendidos = historialTickets.size
        val ingresoPromedio = if (boxesAtendidos > 0) totalRecaudado / boxesAtendidos else 0.0
        
        val tipoBoxMasIngresos = historialTickets.groupBy { it.tipoBox }
            .mapValues { entry -> entry.value.sumOf { it.montoPagado } }
            .maxByOrNull { it.value }?.key

        val boxesDisponibles = boxes.count { it.estado is EstadoBox.Libre }

        println("-----------------------------------")
        println("Total recaudado: $${"%.0f".format(totalRecaudado)}")
        println("Cantidad de boxes atendidos: $boxesAtendidos")
        println("Ingreso promedio: $${"%.0f".format(ingresoPromedio)}")
        println("Tipo de box que más ingresos generó: $tipoBoxMasIngresos")
        println("Boxes disponibles al cierre: $boxesDisponibles")
    }

    fun boxesDisponibles(): Int = boxes.count { it.estado is EstadoBox.Libre }

    fun boxesIsapreTurno(): List<String> = historialTickets.filter { it.paciente.tipoPaciente == TipoPaciente.Isapre }.map { it.codigo }

    fun ingresoPromedioPorBox(): Double = if (historialTickets.isNotEmpty()) historialTickets.sumOf { it.montoPagado } / historialTickets.size else 0.0

    fun codigosBoxesFinalizados(): List<String> = historialTickets.map { it.codigo }

    fun boxConMasTiempoDeUso(): String? = historialTickets.maxByOrNull { it.tiempoMinutos }?.codigo
}
