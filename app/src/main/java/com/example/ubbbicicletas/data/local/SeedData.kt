package com.example.ubbbicicletas.data.local

import java.util.concurrent.TimeUnit

object SeedData {

    fun users(): List<UserEntity> = listOf(
        UserEntity(
            id = 1L,
            rut = "20.458.912-3",
            nombre = "Matías González",
            carrera = "Ingeniería Civil en Informática",
            anioIngreso = "2022-1",
            telefono = "+56 9 8412 3390",
            correoInstitucional = "matias.gonzalez@alumnos.ubiobio.cl",
            correoPersonal = "matias.gonzalez.dev@gmail.com",
            role = UserRole.STUDENT.name,
            campus = "Concepción"
        ),
        UserEntity(
            id = 2L,
            rut = "15.892.340-K",
            nombre = "Carlos Mendoza",
            carrera = "Seguridad y Control de Campus",
            anioIngreso = "2019-1",
            telefono = "+56 9 7102 4418",
            correoInstitucional = "carlos.mendoza@ubiobio.cl",
            correoPersonal = "cmendoza.seguridad@gmail.com",
            role = UserRole.GUARD.name,
            campus = "Concepción",
            guardZone = "Sector Norte · Gantes / Gimnasio",
            posX = 0.24f,
            posY = 0.45f
        ),
        UserEntity(
            id = 3L,
            rut = "21.114.620-5",
            nombre = "Valentina Rojas",
            carrera = "Arquitectura",
            anioIngreso = "2023-1",
            telefono = "+56 9 9321 7745",
            correoInstitucional = "valentina.rojas@alumnos.ubiobio.cl",
            correoPersonal = "valen.rojas@gmail.com",
            role = UserRole.STUDENT.name,
            campus = "Concepción"
        ),
        UserEntity(
            id = 4L,
            rut = "20.774.319-1",
            nombre = "Sebastián Paredes",
            carrera = "Ingeniería Civil Industrial",
            anioIngreso = "2021-1",
            telefono = "+56 9 6520 1189",
            correoInstitucional = "sebastian.paredes@alumnos.ubiobio.cl",
            correoPersonal = "seba.paredes@gmail.com",
            role = UserRole.STUDENT.name,
            campus = "Concepción"
        ),
        UserEntity(
            id = 5L,
            rut = "21.309.844-8",
            nombre = "Camila Herrera",
            carrera = "Diseño Industrial",
            anioIngreso = "2023-1",
            telefono = "+56 9 8845 9012",
            correoInstitucional = "camila.herrera@alumnos.ubiobio.cl",
            correoPersonal = "cami.herrera@gmail.com",
            role = UserRole.STUDENT.name,
            campus = "Concepción"
        ),
        UserEntity(
            id = 6L,
            rut = "16.410.228-3",
            nombre = "Patricia Morales",
            carrera = "Seguridad y Control de Campus",
            anioIngreso = "2020-1",
            telefono = "+56 9 7645 2011",
            correoInstitucional = "patricia.morales@ubiobio.cl",
            correoPersonal = "pmorales.seguridad@gmail.com",
            role = UserRole.GUARD.name,
            campus = "Concepción",
            guardZone = "Explanada Central · Biblioteca",
            posX = 0.50f,
            posY = 0.48f
        ),
        UserEntity(
            id = 7L,
            rut = "14.920.815-9",
            nombre = "Roberto Díaz",
            carrera = "Seguridad y Control de Campus",
            anioIngreso = "2018-1",
            telefono = "+56 9 6891 5530",
            correoInstitucional = "roberto.diaz@ubiobio.cl",
            correoPersonal = "rdiaz.seguridad@gmail.com",
            role = UserRole.GUARD.name,
            campus = "Concepción",
            guardZone = "Sector Poniente · Ingeniería / FACE",
            posX = 0.75f,
            posY = 0.46f
        )
    )

    fun vehicles(): List<VehicleEntity> = listOf(
        VehicleEntity(
            id = 1L,
            userId = 1L,
            tipo = VehicleType.BICICLETA.name,
            marca = "Trek",
            modelo = "Marlin 6 Gen 3",
            color = "Azul Marino",
            numeroSerie = "WTU-294-8821",
            notas = "Candado U-Lock Kryptonite + luz trasera roja",
            esPrincipal = true
        ),
        VehicleEntity(
            id = 2L,
            userId = 1L,
            tipo = VehicleType.SCOOTER.name,
            marca = "Xiaomi",
            modelo = "Electric Scooter 4 Pro",
            color = "Negro Mate",
            numeroSerie = "MI-SC4-1190",
            notas = "Plegable con timbre metálico",
            esPrincipal = false
        ),
        VehicleEntity(
            id = 3L,
            userId = 3L,
            tipo = VehicleType.BICICLETA.name,
            marca = "Oxford",
            modelo = "Merak 1 Aro 29",
            color = "Rojo Carmesí",
            numeroSerie = "OXF-552-0194",
            notas = "Canasto delantero negro",
            esPrincipal = true
        ),
        VehicleEntity(
            id = 4L,
            userId = 4L,
            tipo = VehicleType.BICICLETA.name,
            marca = "Giant",
            modelo = "Talon 2",
            color = "Gris Grafito",
            numeroSerie = "GNT-774-2091",
            notas = "Parrilla trasera y porta botella",
            esPrincipal = true
        ),
        VehicleEntity(
            id = 5L,
            userId = 5L,
            tipo = VehicleType.SCOOTER.name,
            marca = "Segway",
            modelo = "Ninebot Max G30",
            color = "Negro / Amarillo",
            numeroSerie = "SGW-331-9902",
            notas = "Sticker UBB en el mástil",
            esPrincipal = true
        )
    )

    fun bikeRacks(): List<BikeRackEntity> = listOf(
        BikeRackEntity(
            id = 1L,
            codigo = "GANTES",
            nombre = "Edificio Gantes",
            campus = "Concepción",
            zona = "Acceso Principal · Av. Collao",
            capacidadTotal = 20,
            tieneTecho = true,
            tieneCamaras = true,
            tieneGuardia = true,
            horario = "07:30 - 21:30",
            posX = 0.24f,
            posY = 0.28f,
            spotStartNumber = 1
        ),
        BikeRackEntity(
            id = 2L,
            codigo = "ING",
            nombre = "Facultad de Ingeniería",
            campus = "Concepción",
            zona = "Sector CITEC / Laboratorios ICI",
            capacidadTotal = 18,
            tieneTecho = true,
            tieneCamaras = true,
            tieneGuardia = false,
            horario = "07:30 - 21:00",
            posX = 0.72f,
            posY = 0.24f,
            spotStartNumber = 21
        ),
        BikeRackEntity(
            id = 3L,
            codigo = "BIBLIO",
            nombre = "Biblioteca Central",
            campus = "Concepción",
            zona = "Explanada Central UBB",
            capacidadTotal = 16,
            tieneTecho = true,
            tieneCamaras = true,
            tieneGuardia = true,
            horario = "08:00 - 20:30",
            posX = 0.49f,
            posY = 0.50f,
            spotStartNumber = 39
        ),
        BikeRackEntity(
            id = 4L,
            codigo = "GIM",
            nombre = "Gimnasio y Deportes",
            campus = "Concepción",
            zona = "Sector Canchas Norte",
            capacidadTotal = 12,
            tieneTecho = false,
            tieneCamaras = true,
            tieneGuardia = false,
            horario = "08:00 - 21:00",
            posX = 0.26f,
            posY = 0.76f,
            spotStartNumber = 55
        ),
        BikeRackEntity(
            id = 5L,
            codigo = "FACE",
            nombre = "FACE y Aulas AA",
            campus = "Concepción",
            zona = "Sector Poniente · Aulas",
            capacidadTotal = 14,
            tieneTecho = true,
            tieneCamaras = false,
            tieneGuardia = false,
            horario = "08:00 - 20:00",
            posX = 0.76f,
            posY = 0.72f,
            spotStartNumber = 67
        )
    )

    fun parkingRecords(now: Long = System.currentTimeMillis()): List<ParkingRecordEntity> {
        val hour = TimeUnit.HOURS.toMillis(1)
        val day = TimeUnit.DAYS.toMillis(1)
        return listOf(
            // Registros activos de otros estudiantes (para mostrar ocupación real en mapa y panel de guardia)
            ParkingRecordEntity(
                id = 1L,
                userId = 3L,
                vehicleId = 3L,
                rackId = 2L,
                spotNumber = 24,
                qrCode = "UBB-BICI-Estacionamiento:24",
                checkInMillis = now - (2 * hour + 18 * 60_000L),
                checkOutMillis = null,
                status = ParkingStatus.ACTIVE.name
            ),
            ParkingRecordEntity(
                id = 2L,
                userId = 4L,
                vehicleId = 4L,
                rackId = 1L,
                spotNumber = 5,
                qrCode = "UBB-BICI-Estacionamiento:5",
                checkInMillis = now - (3 * hour + 42 * 60_000L),
                checkOutMillis = null,
                status = ParkingStatus.ACTIVE.name
            ),
            ParkingRecordEntity(
                id = 3L,
                userId = 5L,
                vehicleId = 5L,
                rackId = 3L,
                spotNumber = 41,
                qrCode = "UBB-BICI-Estacionamiento:41",
                checkInMillis = now - (54 * 60_000L),
                checkOutMillis = null,
                status = ParkingStatus.ACTIVE.name
            ),
            // Historial realista del estudiante demo (Matías)
            ParkingRecordEntity(
                id = 4L,
                userId = 1L,
                vehicleId = 1L,
                rackId = 2L,
                spotNumber = 22,
                qrCode = "UBB-BICI-Estacionamiento:22",
                checkInMillis = now - (1 * day + 5 * hour),
                checkOutMillis = now - (1 * day + 1 * hour + 15 * 60_000L),
                status = ParkingStatus.COMPLETED.name
            ),
            ParkingRecordEntity(
                id = 5L,
                userId = 1L,
                vehicleId = 2L,
                rackId = 3L,
                spotNumber = 40,
                qrCode = "UBB-BICI-Estacionamiento:40",
                checkInMillis = now - (2 * day + 6 * hour),
                checkOutMillis = now - (2 * day + 3 * hour + 20 * 60_000L),
                status = ParkingStatus.COMPLETED.name
            ),
            ParkingRecordEntity(
                id = 6L,
                userId = 1L,
                vehicleId = 1L,
                rackId = 1L,
                spotNumber = 3,
                qrCode = "UBB-BICI-Estacionamiento:3",
                checkInMillis = now - (4 * day + 4 * hour),
                checkOutMillis = now - (4 * day + 30 * 60_000L),
                status = ParkingStatus.COMPLETED.name
            ),
            ParkingRecordEntity(
                id = 7L,
                userId = 1L,
                vehicleId = 1L,
                rackId = 5L,
                spotNumber = 69,
                qrCode = "UBB-BICI-Estacionamiento:69",
                checkInMillis = now - (6 * day + 7 * hour),
                checkOutMillis = now - (6 * day + 2 * hour + 45 * 60_000L),
                status = ParkingStatus.COMPLETED.name
            )
        )
    }

    fun incidents(now: Long = System.currentTimeMillis()): List<IncidentEntity> {
        val hour = TimeUnit.HOURS.toMillis(1)
        return listOf(
            IncidentEntity(
                id = 1L,
                rackId = 1L,
                spotNumber = 5,
                recordId = 2L,
                reporterName = "Carlos Mendoza (Guardia)",
                tipo = "Candado mal asegurado",
                descripcion = "Se observó bicicleta Giant gris en puesto #5 con cadena suelta en la rueda delantera. Se notificó preventivamente.",
                severity = "MEDIA",
                createdAtMillis = now - (1 * hour + 10 * 60_000L),
                resolved = false
            ),
            IncidentEntity(
                id = 2L,
                rackId = 4L,
                spotNumber = 57,
                recordId = null,
                reporterName = "Ronda Vespertina",
                tipo = "Iluminación deficiente",
                descripcion = "Foco lateral del bicicletero Gimnasio parpadeando. Mantención ya reparó la luminaria.",
                severity = "BAJA",
                createdAtMillis = now - (28 * hour),
                resolved = true,
                resolvedAtMillis = now - (16 * hour)
            )
        )
    }
}
