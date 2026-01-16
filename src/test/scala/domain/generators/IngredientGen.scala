package es.eriktorr
package domain.generators

import domain.generators.AmountGen.amountGen
import domain.{Amount, Ingredient}
import spec.StringGenerators.alphaNumericStringBetween

import cats.implicits.catsSyntaxTuple2Semigroupal
import org.scalacheck.Gen
import org.scalacheck.cats.implicits.given

object IngredientGen:
  private val itemGen =
    alphaNumericStringBetween(4, 12)
      .map(Ingredient.Item.apply)

  def ingredientGen(
      itemGen: Gen[Ingredient.Item] = itemGen,
      amountGen: Gen[Amount] = amountGen(),
  ): Gen[Ingredient] =
    (
      itemGen,
      amountGen,
    ).mapN(Ingredient.apply)
