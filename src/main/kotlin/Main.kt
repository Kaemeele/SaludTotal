package org.example

import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val sistema = SistemaSaludTotal()

    sistema.registrarEntrada("RN12PA", "Juan Pérez", TipoPaciente.Isapre, TipoBox.General)
    sistema.registrarEntrada("RN99ZA", "María López", TipoPaciente.Particular, TipoBox.General)
    sistema.registrarEntrada("RN22TO", "Carlos Ruiz", TipoPaciente.Particular, TipoBox.Especialidad)
    sistema.registrarEntrada("RN44RG", "Ana Torres", TipoPaciente.Fonasa, TipoBox.Urgencia, conCirugia = true)
    sistema.registrarEntrada("RN77RG", "Luis Soto", TipoPaciente.Particular, TipoBox.Urgencia, conCirugia = false)
    
    sistema.registrarEntrada("123ABC", "Error Format", TipoPaciente.Particular, TipoBox.General)

    println("\n--- Procesando Salidas ---")
    sistema.registrarSalida("RN12PA", 75)
    sistema.registrarSalida("RN99ZA", 180)
    sistema.registrarSalida("RN22TO", 12)
    sistema.registrarSalida("RN44RG", 120)
    sistema.registrarSalida("RN77RG", 45)

    println("\n--- Consultas de Negocio ---")
    println("Boxes disponibles: ${sistema.boxesDisponibles()}")
    println("Historial de pacientes Isapre: ${sistema.boxesIsapreTurno()}")
    println("Ingreso promedio por box: ${sistema.ingresoPromedioPorBox()}")
    println("Códigos finalizados: ${sistema.codigosBoxesFinalizados()}")
    println("Código con más tiempo de uso: ${sistema.boxConMasTiempoDeUso()}")

    println()
    sistema.mostrarReporteCierre()
}