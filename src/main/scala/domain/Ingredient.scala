package es.eriktorr
package domain

import common.types.Refined.*
import common.types.RefinedError

import cats.derived.*
import cats.{Eq, Show}
import io.circe.Codec

final case class Ingredient(
    item: Ingredient.Item,
    amount: Amount,
) derives Eq,
      Show,
      Codec

object Ingredient:
  opaque type Item <: String = String

  object Item:
    private def fromString(
        value: String,
    ): Either[RefinedError, Item] =
      value.asNonBlank("Item")

    def apply(value: String): Item =
      value.unsafeFrom(Item.fromString)

    given Eq[Item] = Eq.fromUniversalEquals

    given Show[Item] = Show.fromToString

    given Codec[Item] = Codec.fromRefinedString(Item.fromString)
  end Item
