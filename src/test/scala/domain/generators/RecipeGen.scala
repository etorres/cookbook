package es.eriktorr
package domain.generators

import domain.generators.IngredientGen.ingredientGen
import domain.{Ingredient, Recipe}
import spec.StringGenerators.alphaNumericStringBetween

import cats.data.NonEmptyList
import cats.implicits.catsSyntaxTuple6Semigroupal
import org.scalacheck.Gen
import org.scalacheck.cats.implicits.given

object RecipeGen:
  private def titleGen =
    alphaNumericStringBetween(4, 12)
      .map(Recipe.Title.apply)

  private def preparationTimeGen =
    val range = Recipe.PreparationTime.range
    Gen
      .choose(range.start, range.end)
      .map(Recipe.PreparationTime.apply)

  private def cookTimeGen =
    val range = Recipe.CookTime.range
    Gen
      .choose(range.start, range.end)
      .map(Recipe.CookTime.apply)

  private def servingsGen =
    val range = Recipe.Servings.range
    Gen
      .choose(range.start, range.end)
      .map(Recipe.Servings.apply)

  private val ingredientsGen =
    (for
      size <- Gen.choose(1, 3)
      steps <- Gen.listOfN(size, ingredientGen())
    yield steps).map(NonEmptyList.fromListUnsafe)

  private val stepGen =
    alphaNumericStringBetween(4, 12)
      .map(Recipe.Step.apply)

  private val stepsGen =
    (for
      size <- Gen.choose(1, 3)
      steps <- Gen.listOfN(size, stepGen)
    yield steps).map(NonEmptyList.fromListUnsafe)

  def recipeGen(
      titleGen: Gen[Recipe.Title] = titleGen,
      preparationTimeGen: Gen[Recipe.PreparationTime] = preparationTimeGen,
      cookTimeGen: Gen[Recipe.CookTime] = cookTimeGen,
      servingsGen: Gen[Recipe.Servings] = servingsGen,
      ingredientsGen: Gen[NonEmptyList[Ingredient]] = ingredientsGen,
      stepsGen: Gen[NonEmptyList[Recipe.Step]] = stepsGen,
  ): Gen[Recipe] =
    (
      titleGen,
      preparationTimeGen,
      cookTimeGen,
      servingsGen,
      ingredientsGen,
      stepsGen,
    ).mapN(Recipe.apply)
