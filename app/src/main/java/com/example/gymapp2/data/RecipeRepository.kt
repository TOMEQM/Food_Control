package com.example.gymapp2.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object RecipeRepository {

    val availableUnits = listOf("g", "kg", "ml", "l", "szt", "łyżka", "łyżeczka", "szklanka", "szczypta")

    val sampleRecipes = listOf(
        Recipe(
            id = 1,
            title = "Omlet z jajek i dodatków",
            description = "Szybki i pożywny omlet – idealny na śniadanie lub szybką kolację.",
            prepTime = "10 min",
            keywords = listOf("jajko", "jajka", "mleko", "ser", "szczypiorek", "szynka", "pomidor"),
            ingredients = listOf("3 jajka", "2 łyżki mleka", "garść startego sera", "sól, pieprz, masło"),
            instructions = listOf(
                "Roztrzep jajka z mlekiem, solą i pieprzem (ok. 1 min).",
                "Rozgrzej masło na patelni i wlej masę jajeczną (ok. 1 min).",
                "Gdy spód się zetnie, posyp serem i szynką, zwiń na pół i smaż na wolnym ogniu przez 3-4 minuty."
            ),
            searchQuery = "przepis omlet z jajek"
        ),
        Recipe(
            id = 2,
            title = "Naleśniki ze słodkim twarogiem",
            description = "Klasyczne naleśniki z nadzieniem twarogowym.",
            prepTime = "25 min",
            keywords = listOf("twaróg", "twarog", "mleko", "jajka", "jajko", "mąka", "maka", "cukier"),
            ingredients = listOf("1 szklanka mąki", "1 szklanka mleka", "2 jajka", "250g twarogu", "2 łyżki cukru waniliowego"),
            instructions = listOf(
                "Zmiksuj mąkę, mleko, jajka i szczyptę soli na gładkie ciasto (ok. 3 min).",
                "Usmaż cienkie naleśniki na rozgrzanej patelni (ok. 2 minuty na każdy naleśnik).",
                "Wymieszaj twaróg z cukrem waniliowym i rozsmaruj na naleśnikach (ok. 5 min)."
            ),
            searchQuery = "przepis nalesniki z twarogiem"
        ),
        Recipe(
            id = 3,
            title = "Pierś z kurczaka z warzywami i ryżem",
            description = "Zdrowy i zbilansowany posiłek obiad, idealny na trening.",
            prepTime = "30 min",
            keywords = listOf("kurczak", "piersi", "ryż", "ryz", "warzywa", "papryka", "cebula", "brokuł"),
            ingredients = listOf("200g piersi z kurczaka", "100g ryżu", "ulubione warzywa", "oliwa z oliwek", "przyprawa do kurczaka"),
            instructions = listOf(
                "Ugotuj ryż we wrzącej, osolonej wodzie (ok. 15 minut).",
                "Pokrój kurczaka i warzywa w kostkę (ok. 5 minut).",
                "Podsmaż kurczaka na oliwie przez 5 minut, dodaj warzywa i smaż do miękkości przez kolejne 5-7 minut. Podawaj z ryżem."
            ),
            searchQuery = "przepis piers z kurczaka z warzywami"
        ),
        Recipe(
            id = 4,
            title = "Koktajl bananowo-owocowy",
            description = "Świetne wykorzystanie dojrzałych bananów i mleka/jogurtu.",
            prepTime = "5 min",
            keywords = listOf("banan", "banany", "mleko", "jogurt", "truskawki", "owoce", "miód"),
            ingredients = listOf("2 dojrzałe banany", "250ml mleka lub jogurtu", "1 łyżeczka miodu"),
            instructions = listOf(
                "Obierz banany i pokrój na kawałki (ok. 1 min).",
                "Wrzuć banany do blendera, wlej mleko i dodaj miód (ok. 1 min).",
                "Zblenduj na wysokich obrotach na gładką masę przez ok. 1-2 minuty."
            ),
            searchQuery = "przepis koktajl bananowy"
        ),
        Recipe(
            id = 5,
            title = "Zapiekanka z chleba i sera",
            description = "Pyszny sposób na wykorzystanie czerstwego chleba i sera.",
            prepTime = "15 min",
            keywords = listOf("chleb", "bułka", "ser", "szynka", "pomidor", "masło", "jajko"),
            ingredients = listOf("Kilka skrawków chleba", "100g sera żółtego", "masło", "pomidor lub szynka"),
            instructions = listOf(
                "Posmaruj chleb masłem i ułóż w naczyniu żaroodpornym (ok. 3 min).",
                "Przełóż plastrami sera i pomidora/szynki (ok. 2 min).",
                "Zapiekaj w piekarniku nagrzanym do 180°C przez 10-12 minut."
            ),
            searchQuery = "przepis zapiekanka z chleba"
        ),
        Recipe(
            id = 6,
            title = "Płatki owsiane z owocami i miodem",
            description = "Pożywne śniadanie dające mnóstwo energii.",
            prepTime = "8 min",
            keywords = listOf("płatki", "platki", "owsiane", "mleko", "woda", "jabłko", "jablko", "banan", "miód"),
            ingredients = listOf("5 łyżek płatków owsianych", "200ml mleka", "1 pokrojone jabłko/banan", "szczypta cynamonu"),
            instructions = listOf(
                "Zagotuj mleko z płatkami owsianymi i gotuj na małym ogniu przez 3-5 minut.",
                "Pokrój owoce (ok. 2 min).",
                "Przełóż owsiankę do miseczki, dodaj owoce, cynamon i miód."
            ),
            searchQuery = "przepis owsianka z owocami"
        )
    )

    fun getSuggestedRecipes(
        products: List<Product>,
        customRecipes: List<RecipeEntity> = emptyList()
    ): List<Recipe> {
        val convertedCustom = customRecipes.map { entity ->
            val ingredientsList = entity.ingredients.map {
                val formattedAmount = if (it.amount % 1.0 == 0.0) it.amount.toInt().toString() else it.amount.toString()
                "${it.name} ($formattedAmount ${it.unit})"
            }
            Recipe(
                id = -entity.id, // ujemne ID dla własnych przepisów
                title = entity.title,
                description = "Własny przepis",
                prepTime = if (entity.prepTime.isNotBlank()) entity.prepTime else "15 min",
                keywords = entity.ingredients.map { it.name.lowercase() },
                ingredients = ingredientsList,
                instructions = listOf(entity.instructions),
                searchQuery = "przepis ${entity.title}"
            )
        }

        val allRecipes = convertedCustom + sampleRecipes

        if (products.isEmpty()) return allRecipes

        val productNames = products.map { it.name.lowercase() }

        val matched = allRecipes.filter { recipe ->
            recipe.keywords.any { keyword ->
                productNames.any { productName -> productName.contains(keyword) || keyword.contains(productName) }
            }
        }

        return if (matched.isNotEmpty()) {
            (matched + allRecipes.filterNot { it in matched }).distinctBy { it.id }
        } else {
            allRecipes
        }
    }

    fun openWebRecipe(context: Context, query: String) {
        val searchPhrase = when {
            query.startsWith("przepisy z wykorzystaniem") || query.startsWith("dania z") -> query
            query.startsWith("przepis ") -> "przepisy z wykorzystaniem " + query.removePrefix("przepis ")
            else -> "przepisy z wykorzystaniem $query"
        }

        val encodedQuery = URLEncoder.encode(searchPhrase, StandardCharsets.UTF_8.toString())
        val url = "https://www.google.com/search?q=$encodedQuery"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}
