package com.pmdm.recetas.data.mocks

class RecetaDaoMock {
    private val recetas = mutableListOf(
        RecetaMock(
            id = 1,
            name = "Magdalenas de la abuela",
            description = "Fabulosas magdalenas con pepitas de chocolate y un suave sabor a naranja.",
            chef = "Carlos Arguiñano",
            urlPhoto = "http://10.0.2.2/recetas/magdalenas.png",
            likes = 8,
            liked = false
        ),
        RecetaMock(
            id = 2,
            name = "Pan casero con tomates secos",
            description = "Novedoso pan casero con un estimulante sabor a tomates secos, perfecto para acompañar platos de cuchara",
            chef = "Carlos Arguiñano",
            urlPhoto = "http://10.0.2.2/recetas/pan.png",
            likes = 3,
            liked = false
        ),
        RecetaMock(
            id = 3,
            name = "Ensalada multicolor con nueces",
            description = "Receta sencilla y rápida que dejará impresionados a todos tus invitados.",
            chef = "Sonia de la Oz",
            urlPhoto = "http://10.0.2.2/recetas/ensalada.png",
            likes = 5,
            liked = false
        ),
        RecetaMock(
            id = 4,
            name = "Caldo de almendras, pasas y calabaza",
            description = "Estupenda sopa vejetal de invierno, con un sabor exótico inmejorable",
            chef = "Mohamed Aldalay",
            urlPhoto = null,
            likes = 12,
            liked = false
        )
    )

    /** Devuelve todas las recetas del catálogo simulado. */
    fun get(): List<RecetaMock> = recetas

    /**
     * Sustituye la receta con el mismo [RecetaMock.id] y devuelve la receta resultante.
     * Lanza [NoSuchElementException] si no existe receta con ese id.
     */
    fun updateReceta(recetaRemota: RecetaMock): RecetaMock {
        val indice = recetas.indexOfFirst { it.id == recetaRemota.id }
        require(indice >= 0) { "No existe receta con id ${recetaRemota.id}" }
        recetas[indice] = recetaRemota
        return recetas[indice]
    }
}