package es.eriktorr
package domain

import common.types.Refined.*
import common.types.RefinedError

import cats.collections.Range
import cats.data.NonEmptyList
import cats.derived.*
import cats.{Eq, Show}
import io.circe.{Codec, Decoder, Encoder}

import scala.concurrent.duration.{DurationInt, FiniteDuration}

final case class Recipe(
    title: Recipe.Title,
    preparationTime: Recipe.PreparationTime,
    cookTime: Recipe.CookTime,
    servings: Recipe.Servings,
    ingredients: NonEmptyList[Ingredient],
    steps: NonEmptyList[Recipe.Step],
) derives Eq,
      Show,
      Codec

object Recipe:
  opaque type Title <: String = String

  object Title:
    private def fromString(
        value: String,
    ): Either[RefinedError, Title] =
      value.asNonBlank("Title")

    def apply(value: String): Title =
      value.unsafeFrom(Title.fromString)

    given Eq[Title] = Eq.fromUniversalEquals

    given Show[Title] = Show.fromToString

    given Codec[Title] = Codec.fromRefinedString(Title.fromString)
  end Title

  opaque type PreparationTime <: FiniteDuration = FiniteDuration

  object PreparationTime:
    val range: Range[FiniteDuration] = Range(1.minute, 1.day)

    private def fromDuration(
        value: FiniteDuration,
    ): Either[RefinedError, PreparationTime] =
      value.refineToRange("Preparation time", range)

    def apply(value: FiniteDuration): PreparationTime =
      value.unsafeFrom(PreparationTime.fromDuration)

    given Eq[PreparationTime] = Eq.fromUniversalEquals

    given Show[PreparationTime] = Show.fromToString

    given Codec[PreparationTime] =
      Codec.fromRefinedDuration(PreparationTime.fromDuration)
  end PreparationTime

  opaque type CookTime <: FiniteDuration = FiniteDuration

  object CookTime:
    val range: Range[FiniteDuration] = Range(1.minute, 1.day)

    private def fromDuration(
        value: FiniteDuration,
    ): Either[RefinedError, CookTime] =
      value.refineToRange("Cook time", range)

    def apply(value: FiniteDuration): CookTime =
      value.unsafeFrom(CookTime.fromDuration)

    given Eq[CookTime] = Eq.fromUniversalEquals

    given Show[CookTime] = Show.fromToString

    given Codec[CookTime] =
      Codec.fromRefinedDuration(CookTime.fromDuration)
  end CookTime

  opaque type Servings <: Int = Int

  object Servings:
    val range: Range[Int] = Range(1, 100)

    private def fromInt(
        value: Int,
    ): Either[RefinedError, Servings] =
      value.refineToRange("Servings", range)

    def apply(value: Int): Servings =
      value.unsafeFrom(Servings.fromInt)

    given Eq[Servings] = Eq.fromUniversalEquals

    given Show[Servings] = Show.fromToString

    given Codec[Servings] =
      Codec.fromRefinedInt(Servings.fromInt)
  end Servings

  opaque type Step <: String = String

  object Step:
    private def fromString(
        value: String,
    ): Either[RefinedError, Step] =
      value.asNonBlank("Step")

    def apply(value: String): Step =
      value.unsafeFrom(Step.fromString)

    given Eq[Step] = Eq.fromUniversalEquals

    given Show[Step] = Show.fromToString

    given Codec[Step] = Codec.fromRefinedString(Step.fromString)
  end Step
