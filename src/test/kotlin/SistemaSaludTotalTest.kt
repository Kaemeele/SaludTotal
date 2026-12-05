package org.example

import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SistemaSaludTotalTest {

    @Test
    fun `BoxGeneral aplica descuento de 20 porciento en tiempo para Isapre`() {
        val box = BoxGeneral(1)
        val atencion = Atencion(
            codigo = "RN12PA",
            paciente = Paciente("Juan Pérez", TipoPaciente.Isapre),
            fechaHoraIngreso = LocalDateTime.now(),
            tipoBox = TipoBox.General
        )

        val subtotal = box.calcularSubtotal(atencion, 75)
        assertEquals(8000.0, subtotal, 0.01)
    }

    @Test
    fun `BoxEspecialidad cobra cero cuando la atencion es menor a 15 minutos`() {
        val box = BoxEspecialidad(5)
        val atencion = Atencion(
            codigo = "RN22TO",
            paciente = Paciente("Carlos Ruiz", TipoPaciente.Particular),
            fechaHoraIngreso = LocalDateTime.now(),
            tipoBox = TipoBox.Especialidad
        )

        assertEquals(0.0, box.calcularSubtotal(atencion, 12), 0.01)
        assertEquals(3750.0, box.calcularSubtotal(atencion, 15), 0.01)
    }

    @Test
    fun `BoxUrgencia aplica recargo de 30 porciento cuando hay cirugia`() {
        val box = BoxUrgencia(8)
        val sinCirugia = Atencion(
            codigo = "RN77RG",
            paciente = Paciente("Luis Soto", TipoPaciente.Particular),
            fechaHoraIngreso = LocalDateTime.now(),
            tipoBox = TipoBox.Urgencia,
            conCirugia = false
        )
        val conCirugia = sinCirugia.copy(codigo = "RN44RG", conCirugia = true)

        assertEquals(25000.0, box.calcularSubtotal(sinCirugia, 60), 0.01)
        assertEquals(32500.0, box.calcularSubtotal(conCirugia, 60), 0.01)
    }

    @Test
    fun `codigo invalido no ocupa ningun box ni interrumpe el sistema`() = runBlocking {
        val sistema = SistemaSaludTotal()

        sistema.registrarEntrada("123ABC", "Paciente Invalido", TipoPaciente.Particular, TipoBox.General)

        assertEquals(10, sistema.boxesDisponibles())
        assertTrue(sistema.codigosBoxesFinalizados().isEmpty())
    }

    @Test
    fun `salida de codigo inexistente mantiene el sistema operativo`() = runBlocking {
        val sistema = SistemaSaludTotal()

        sistema.registrarSalida("XX99XX", 30)

        assertEquals(10, sistema.boxesDisponibles())
        assertNull(sistema.boxConMasTiempoDeUso())
    }

    @Test
    fun `flujo completo de entrada y salida emite ticket y actualiza consultas`() = runBlocking {
        val sistema = SistemaSaludTotal()

        sistema.registrarEntrada("RN12PA", "Juan Pérez", TipoPaciente.Isapre, TipoBox.General)
        assertEquals(9, sistema.boxesDisponibles())

        sistema.registrarSalida("RN12PA", 75)
        assertEquals(10, sistema.boxesDisponibles())
        assertEquals(listOf("RN12PA"), sistema.codigosBoxesFinalizados())
        assertEquals(listOf("RN12PA"), sistema.boxesIsapreTurno())
        assertEquals("RN12PA", sistema.boxConMasTiempoDeUso())
        assertEquals(9520.0, sistema.ingresoPromedioPorBox(), 0.01)
    }
}
