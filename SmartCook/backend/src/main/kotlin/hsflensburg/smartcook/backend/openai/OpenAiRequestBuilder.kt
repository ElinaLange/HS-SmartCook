package hsflensburg.smartcook.backend.openai

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody


class OpenAiRequestBuilder {
    private val mapper = ObjectMapper()


    /**
     * Kapselt das Bauen des OpenAI-Requests:
     * - Modell setzen
     * - Prompt zusammenbauen
     * - Header und Body konfigurieren
     */
    fun fetchRecipeFromUrlRequest(jsonResponse: String): Request {
        val payloadNode: ObjectNode = mapper.createObjectNode().apply {
            put("model", "gpt-4o")
            put(
                "input", buildString {
                    append(jsonResponse)
                    append(
                        """
                        mach daraus eine Json, die nur das Rezept abbildet.
                        Die description darf nicht länger als 250 Zeichen sein.
                        Falls ein Fehler auftritt, dieen bitte in Englisch zurückgeben.
                        Erstelle zusätzlich eine Liste `stepActions`, die den gesamten Zubereitungsprozess vollständig und eindeutig beschreibt – in vielen kleinen, logischen und gut verständlichen Einzelschritten. Halte dich dabei an folgende Regeln:

                        1. **Eine Aktion pro Eintrag:**  
                           Jeder Eintrag in der Liste `stepActions` soll nur **eine einzige Aktion** beschreiben – niemals mehrere in einem Schritt zusammenfassen.

                        2. **Zutaten exakt einmal verwenden:**  
                           Alle Zutaten aus der Zutatenliste müssen **genau einmal verwendet** werden. Keine Zutat darf ausgelassen oder doppelt verwendet werden.

                        3. **Reihenfolge der Zutaten beachten:**  
                           Die Reihenfolge der `stepActions` soll der **natürlichen Reihenfolge beim Kochen oder Backen** entsprechen – z.B. zuerst Flüssigkeiten und Hefe, dann Mehl, dann Kneten usw.

                        4. **Nur eine Zutat pro Schritt:**  
                           Wenn mehrere Zutaten kombiniert werden (z.B. Mehl und Salz), soll für jede Zutat ein eigener `StepAction`-Eintrag erstellt werden.  
                           Falsch: „Mehl und Salz hinzufügen“  
                           Richtig:  
                           - „500 g Mehl hinzufügen“  
                           - „1 TL Salz hinzufügen“

                        5. **Verarbeitungsschritte berücksichtigen:**  
                           Schritte wie **rühren**, **kneten**, **unterheben**, **gehen lassen**, **backen**, **formen** oder **portionieren** müssen ebenfalls als eigene `StepActions` formuliert werden.

                        6. **Technische Prozesse einfügen:**  
                           Notwendige Vorgänge wie z.B. „Backofen auf 200°C vorheizen“, „Teig 40 Minuten gehen lassen“ oder „Pfanne erhitzen“ sollen ebenfalls als `StepActions` enthalten sein – auch wenn keine Zutat direkt beteiligt ist.

                        7. **Vollständigkeit ist Pflicht:**  
                           Der gesamte Koch- oder Backprozess soll vollständig und lückenlos abgedeckt werden – von Anfang (z.B. Vorheizen) bis Ende (z.B. Backen oder Servieren).

                        8. **Klare Formulierung mit Mengenangabe im Text:**  
                            Die `instruction` jeder `StepAction` muss:
                            - kurz, eindeutig und im **Imperativ** formuliert sein,
                            - **immer die `quantity` und `unit` enthalten, sofern `quantity` nicht `null` ist**,
                            - und die Mengenangabe muss **Teil des Textes** sein, nicht nur im Feld.
                            
                            **Beispiele:**
                            - Richtig: `Siebe 500 g Mehl`
                            - Falsch: `Siebe das Mehl` (wenn `quantity = 500`, `unit = g`)
                            
                            **Wichtig:**  
                            Die Mengenangabe (`quantity + unit`) **muss direkt nach dem Verb** erscheinen, z.B.:  
                            - `Gib 250 ml Wasser in eine Schüssel`  
                            - `Füge 1 TL Salz hinzu`  
                            - `Rühre 100 g Zucker ein`  
                            
                            Es ist **nicht erlaubt**, die Mengenangabe wegzulassen, wenn sie bekannt ist. Auch bei Standardverben wie „Siebe“, „Füge hinzu“ oder „Rühre“ **darf niemals** nur „die Zutat“ ohne Menge stehen.
                            
                            Vermeide Formulierungen wie:
                            - „etwas Mehl“
                            - „eine Prise Zucker“ (außer `quantity = null`)

                        
                        9. **Einheit und Menge bei ungenauen Angaben:**  
                            Falls eine Zutat **keine klare Einheit oder Mengenangabe** hat (z.B. „Pfeffer“, „Salz“ oder „Muskat“):  
                            - Setze `quantity = null` und `unit = ""`  
                            - Oder, wenn möglich, verwende eine sinnvolle Einheit wie `"Prise"` oder `"Messerspitze"`  
                            - Beispiel:  
                              - Falsch: `quantity = 1`, `unit = ""`  
                              - Richtig: `quantity = null`, `unit = ""` oder `unit = "Prise"`
                              
                        10. **Rechtschreibung und sprachliche Korrektheit:**  
                            Achte bei allen `instruction`-Texten auf **korrekte Rechtschreibung, Grammatik und Zeichensetzung**.  
                            - Verwende durchgehend **Hochdeutsch**.  
                            - Achte auf **einheitliche Groß- und Kleinschreibung**, z.B. „Gib 1 TL Salz hinzu“ statt „gib 1 Tl salz hinzu“.  
                            - Satzzeichen wie Punkte am Ende sind **nicht notwendig**, es sei denn, sie dienen der Klarheit.
           
                        11. **Motivierender Abschluss-Schritt:**  
                            Füge am Ende der Liste `stepActions` einen motivierenden Abschlussschritt hinzu.  
                            Beispiele:  
                            - „Du hast es geschafft! Viel Spaß beim Servieren!“  
                            - „Das Gericht ist fertig – guten Appetit!“  
                            - „Viel Freude beim Genießen!“  
                            Der Text soll freundlich, kurz und motivierend sein – optional mit Emoji oder Ausrufezeichen.
        
                        12. **Instruction-Text**:
                               - Imperativ, kurz, hochdeutsch.
                               - Wenn `quantity` bekannt: **Menge + Einheit direkt nach dem Verb im Text** (z. B. „Füge **100 g** Zucker hinzu“).
                               - **KEINE Zeitangaben im Text** (keine „sec“, „s“, „Min“, „h“, „für 30 Min“, „bis 1 h“ usw.). Zeit kommt ausschließlich in die Felder unten.
                               - **Temperatur** darf im Text stehen („Backe bei **180 °C**“) und zusätzlich als Zahl in `temperatureC`.
                        
                        Für jede StepAction MUSS gelten:
                        - action ∈ {wash, rinse, peel, chop, slice, grate, add, pour, mix, whisk, knead,
                             preheat, grease, fill, layer, cover, place, sprinkle, smooth, serve, decorate,
                             bake, boil, simmer, steam, roast, fry, grill,
                             rest, proof, rise, marinate, soak, chill, cool, freeze}
                        Timer-Regeln:
                        - Wenn action ∈ {bake, boil, simmer, steam, roast, fry, grill, rest, proof, rise,
                                         marinate, soak, chill, cool, freeze}:
                            -> `timeMinSec` und `timeMaxSec` setzen (gleich, wenn exakt)
                            -> `needsTimer = true`
                        - Sonst (schneiden, mischen, vorheizen, schichten …):
                            -> `timeMinSec = null`, `timeMaxSec = null`, `needsTimer = false`
                        - `temperatureC` nur bei Bedarf (z. B. backen, braten, grillen).
                        - **Wiederhole Zeitangaben NICHT im `instruction`-Text.**
                            
                        - temperatureC nur, wenn relevant (z. B. backen).
                        - Niemals Zeitfelder bei Wasch-/Schneid-Schritten – auch nicht, wenn eine Zahl im Text vorkommt (z. B. „3 Hähnchenschenkel“).

        
                        data class CreateRecipeRequest(
                            val title: String,
                            val description: String,
                            val imageUrl: String? = null,
                            val tags: Set<String> = emptySet(),
                            val authorId: String,
                            val instructionsText: String? = null,
                            val instructionsUrl: String? = null,
                            val ingredients: List<RecipeIngredientRequest> = emptyList(),
                            val stepActions: List<StepActionRequest> = emptyList()
                        )
                        
                        data class RecipeIngredientRequest(
                            val name: String,
                            val quantity: Double? = null,
                            val unit: String
                        )
                        
                        data class StepActionRequest(
                            val instruction: String,
                            val action: String? = null,
                            val ingredient: String? = null,
                            val quantity: Double? = null,
                            val unit: String? = null,
                            val id: String? = null,
                            val timeMinSec: Int? = null,
                            val timeMaxSec: Int? = null,
                            val temperatureC: Int? = null,
                            val needsTimer: Boolean? = null
                        )
    
                        es soll diese dtos befüllen können
                        Am Ende gib ausschließlich die JSON aus
                        """.trimIndent()
                    )
                }
            )
        }

        val json = mapper.writeValueAsString(payloadNode)
        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()!!
        val requestBody = json.toRequestBody(mediaType)

        return Request.Builder()
            .url("https://api.openai.com/v1/responses")
            .addHeader("Authorization", "Bearer YOUR_API_KEY")
            .post(requestBody)
            .build()
    }

    fun changeRecipeWithAiRequest(recipeJson: String, keyword: String): Request {
        val payloadNode: ObjectNode = mapper.createObjectNode().apply {
            put("model", "gpt-4o")
            put(
                "input", buildString {
                    append(recipeJson)
                    append(
                        """
                        mach daraus eine Json, die das Rezept als **$keyword** Variante beinhaltet. Das vorgegebene Thema oder Sprache, welche durch das **$keyword** impliziert wird, muss unbedingt umgesetzt werden. 
                        Die description darf nicht länger als 250 Zeichen sein.
                        Falls ein Fehler auftritt, dieen bitte in Englisch zurückgeben.
                        Erstelle zusätzlich eine Liste `stepActions`, die den gesamten Zubereitungsprozess vollständig und eindeutig beschreibt – in vielen kleinen, logischen und gut verständlichen Einzelschritten. Halte dich dabei an folgende Regeln:

                        1. **Eine Aktion pro Eintrag:**  
                           Jeder Eintrag in der Liste `stepActions` soll nur **eine einzige Aktion** beschreiben – niemals mehrere in einem Schritt zusammenfassen.

                        2. **Zutaten exakt einmal verwenden:**  
                           Alle Zutaten aus der Zutatenliste müssen **genau einmal verwendet** werden. Keine Zutat darf ausgelassen oder doppelt verwendet werden.

                        3. **Reihenfolge der Zutaten beachten:**  
                           Die Reihenfolge der `stepActions` soll der **natürlichen Reihenfolge beim Kochen oder Backen** entsprechen – z.B. zuerst Flüssigkeiten und Hefe, dann Mehl, dann Kneten usw.

                        4. **Nur eine Zutat pro Schritt:**  
                           Wenn mehrere Zutaten kombiniert werden (z.B. Mehl und Salz), soll für jede Zutat ein eigener `StepAction`-Eintrag erstellt werden.  
                           Falsch: „Mehl und Salz hinzufügen“  
                           Richtig:  
                           - „500 g Mehl hinzufügen“  
                           - „1 TL Salz hinzufügen“

                        5. **Verarbeitungsschritte berücksichtigen:**  
                           Schritte wie **rühren**, **kneten**, **unterheben**, **gehen lassen**, **backen**, **formen** oder **portionieren** müssen ebenfalls als eigene `StepActions` formuliert werden.

                        6. **Technische Prozesse einfügen:**  
                           Notwendige Vorgänge wie z.B. „Backofen auf 200°C vorheizen“, „Teig 40 Minuten gehen lassen“ oder „Pfanne erhitzen“ sollen ebenfalls als `StepActions` enthalten sein – auch wenn keine Zutat direkt beteiligt ist.

                        7. **Vollständigkeit ist Pflicht:**  
                           Der gesamte Koch- oder Backprozess soll vollständig und lückenlos abgedeckt werden – von Anfang (z.B. Vorheizen) bis Ende (z.B. Backen oder Servieren).

                        8. **Klare Formulierung mit Mengenangabe im Text:**  
                            Die `instruction` jeder `StepAction` muss:
                            - kurz, eindeutig und im **Imperativ** formuliert sein,
                            - **immer die `quantity` und `unit` enthalten, sofern `quantity` nicht `null` ist**,
                            - und die Mengenangabe muss **Teil des Textes** sein, nicht nur im Feld.
                            
                            **Beispiele:**
                            - Richtig: `Siebe 500 g Mehl`
                            - Falsch: `Siebe das Mehl` (wenn `quantity = 500`, `unit = g`)
                            
                            **Wichtig:**  
                            Die Mengenangabe (`quantity + unit`) **muss direkt nach dem Verb** erscheinen, z.B.:  
                            - `Gib 250 ml Wasser in eine Schüssel`  
                            - `Füge 1 TL Salz hinzu`  
                            - `Rühre 100 g Zucker ein`  
                            
                            Es ist **nicht erlaubt**, die Mengenangabe wegzulassen, wenn sie bekannt ist. Auch bei Standardverben wie „Siebe“, „Füge hinzu“ oder „Rühre“ **darf niemals** nur „die Zutat“ ohne Menge stehen.
                            
                            Vermeide Formulierungen wie:
                            - „etwas Mehl“
                            - „eine Prise Zucker“ (außer `quantity = null`)

                        
                        9. **Einheit und Menge bei ungenauen Angaben:**  
                            Falls eine Zutat **keine klare Einheit oder Mengenangabe** hat (z.B. „Pfeffer“, „Salz“ oder „Muskat“):  
                            - Setze `quantity = null` und `unit = ""`  
                            - Oder, wenn möglich, verwende eine sinnvolle Einheit wie `"Prise"` oder `"Messerspitze"`  
                            - Beispiel:  
                              - Falsch: `quantity = 1`, `unit = ""`  
                              - Richtig: `quantity = null`, `unit = ""` oder `unit = "Prise"`
                              
                        10. **Rechtschreibung und sprachliche Korrektheit:**  
                            Achte bei allen `instruction`-Texten auf **korrekte Rechtschreibung, Grammatik und Zeichensetzung**.  
                            - Verwende durchgehend **Hochdeutsch**.  
                            - Achte auf **einheitliche Groß- und Kleinschreibung**, z.B. „Gib 1 TL Salz hinzu“ statt „gib 1 Tl salz hinzu“.  
                            - Satzzeichen wie Punkte am Ende sind **nicht notwendig**, es sei denn, sie dienen der Klarheit.
           
                        11. **Motivierender Abschluss-Schritt:**  
                            Füge am Ende der Liste `stepActions` einen motivierenden Abschlussschritt hinzu.  
                            Beispiele:  
                            - „Du hast es geschafft! Viel Spaß beim Servieren!“  
                            - „Das Gericht ist fertig – guten Appetit!“  
                            - „Viel Freude beim Genießen!“  
                            Der Text soll freundlich, kurz und motivierend sein – optional mit Emoji oder Ausrufezeichen.
        
        
                        data class CreateRecipeRequest(
                            val title: String,
                            val description: String,
                            val imageUrl: String? = null,
                            val tags: Set<String> = emptySet(),
                            val authorId: String,
                            val instructionsText: String? = null,
                            val instructionsUrl: String? = null,
                            val ingredients: List<RecipeIngredientRequest> = emptyList(),
                            val stepActions: List<StepActionRequest> = emptyList()
                        )
                        
                        data class RecipeIngredientRequest(
                            val name: String,
                            val quantity: Double? = null,
                            val unit: String
                        )
                        
                        data class StepActionRequest(
                            val instruction: String,
                            val action: String? = null,
                            val ingredient: String? = null,
                            val quantity: Double? = null,
                            val unit: String? = null,
                            val id: String? = null,
                            val timeMinSec: Int? = null,
                            val timeMaxSec: Int? = null,
                            val temperatureC: Int? = null,
                            val needsTimer: Boolean? = null
                        )
    
                        es soll diese dtos befüllen können
                        Am Ende gib ausschließlich die JSON aus
                        """.trimIndent()
                    )
                }
            )
        }

        val json = mapper.writeValueAsString(payloadNode)
        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()!!
        val requestBody = json.toRequestBody(mediaType)

        return Request.Builder()
            .url("https://api.openai.com/v1/responses")
            .addHeader("Authorization", "Bearer YOUR_API_KEY")
            .post(requestBody)
            .build()
    }
}