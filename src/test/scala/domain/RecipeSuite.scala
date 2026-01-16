package es.eriktorr
package domain

import domain.generators.RecipeGen.recipeGen
import spec.JsonProtocolSpec
import spec.JsonProtocolSpec.SuccessJsonTestCase

import cats.data.NonEmptyList

import scala.concurrent.duration.DurationInt

final class RecipeSuite extends JsonProtocolSpec[Recipe]:
  override protected val successTestCases: SuccessJsonTestCase[Recipe] =
    testCasesFrom(
      (
        """{
          |  "title" : "Chocolate Chip Cookies",
          |  "preparationTime" : "15 minutes",
          |  "cookTime" : "10 minutes",
          |  "servings" : 24,
          |  "ingredients" : [
          |    {
          |      "item" : "Flour",
          |      "amount" : "2 cups"
          |    },
          |    {
          |      "item" : "Sugar",
          |      "amount" : "1 cup"
          |    },
          |    {
          |      "item" : "Chocolate Chips",
          |      "amount" : "1.5 cups"
          |    },
          |    {
          |      "item" : "Butter",
          |      "amount" : "1 cup"
          |    },
          |    {
          |      "item" : "Eggs",
          |      "amount" : "2 large"
          |    }
          |  ],
          |  "steps" : [
          |    "Preheat oven to 375°F.",
          |    "Mix dry ingredients.",
          |    "Mix wet ingredients.",
          |    "Combine and add chocolate chips.",
          |    "Bake for 10 minutes."
          |  ]
          |}""".stripMargin,
        Recipe(
          title = "Chocolate Chip Cookies".toTitle,
          preparationTime = 15.minutes.toPreparationTime,
          cookTime = 10.minutes.toCookTime,
          servings = 24.servings,
          ingredients = NonEmptyList.of(
            Ingredient(
              item = "Flour".toItem,
              amount = 2.cups,
            ),
            Ingredient(
              item = "Sugar".toItem,
              amount = 1.cup,
            ),
            Ingredient(
              item = "Chocolate Chips".toItem,
              amount = 1.cup.and_a_half,
            ),
            Ingredient(
              item = "Butter".toItem,
              amount = 1.cup,
            ),
            Ingredient(
              item = "Eggs".toItem,
              amount = 2.large,
            ),
          ),
          steps = NonEmptyList.of(
            "Preheat oven to 375°F.".toStep,
            "Mix dry ingredients.".toStep,
            "Mix wet ingredients.".toStep,
            "Combine and add chocolate chips.".toStep,
            "Bake for 10 minutes.".toStep,
          ),
        ),
      ),
    )
  checkCodec(recipeGen())
