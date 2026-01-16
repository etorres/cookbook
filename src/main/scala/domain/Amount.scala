package es.eriktorr
package domain

import common.types.Refined.*
import common.types.RefinedError

import cats.collections.Range
import cats.derived.*
import cats.implicits.{catsSyntaxEither, catsSyntaxEq, toShow}
import cats.syntax.either.catsSyntaxEitherId
import cats.{Eq, Show}
import io.circe.{Codec, Decoder, Encoder}

import scala.math.BigDecimal.RoundingMode

final case class Amount(
    value: Amount.Value,
    unit: Amount.MeasurementUnit,
) derives Eq:
  override def toString: String =
    val formattedValue =
      if isWhole(value) then integer(value) else fraction(value)
    val pluralizedUnit =
      unit.plural.filter(_ => value > 1).getOrElse(unit.name)
    s"$formattedValue $pluralizedUnit"

  private inline def isWhole(value: Double) =
    math.abs(value - math.round(value)) < 1e-9

  private inline def fraction(value: Amount.Value) =
    formatUsing(value, "%.1f")

  private inline def integer(value: Amount.Value) =
    formatUsing(value, "%.0f")

  private inline def formatUsing(
      value: Amount.Value,
      format: String,
  ) =
    val n: Double = value
    String.format(java.util.Locale.US, format, n)
end Amount

object Amount:
  opaque type Value <: Double = Double

  object Value:
    val range: Range[Double] = Range(1d, 1_000d)

    def fromDouble(
        value: Double,
    ): Either[RefinedError, Value] =
      rounded(value).refineToRange("Value", range)

    private inline def rounded(
        value: Double,
    ) =
      BigDecimal(value)
        .setScale(1, RoundingMode.HALF_UP)
        .doubleValue

    def apply(value: Double): Value =
      value.unsafeFrom(Value.fromDouble)

    given Eq[Value] = Eq.fromUniversalEquals

    given Show[Value] = Show.fromToString

    given Codec[Value] =
      Codec.fromRefinedDouble(Value.fromDouble)
  end Value

  enum MeasurementUnit(
      val name: String,
      val plural: Option[String],
  ) derives Eq,
        Show:
    case Cup extends MeasurementUnit("cup", Some("cups"))
    case Large extends MeasurementUnit("large", None)
    case Tablespoon extends MeasurementUnit("tablespoon", Some("tablespoons"))
  end MeasurementUnit

  private def parse(value: String): Either[String, Amount] =
    value.trim.split("\\s+", 2).toList match
      case valueStr :: unitStr :: Nil =>
        val amount = for
          valueDouble <- valueStr.toDoubleOption
            .toRight(s"Invalid amount value: $valueStr")
          value <- Value.fromDouble(valueDouble).leftMap(_.message)
          unit <- MeasurementUnit.values
            .find(unit => unit.name === unitStr || unit.plural.exists(_ === unitStr))
            .toRight(s"Unsupported unit: $unitStr")
        yield Amount(value, unit)
        amount
      case _ => s"Invalid amount format: $value".asLeft

  given Show[Amount] = Show.fromToString

  given Decoder[Amount] =
    Decoder.decodeString.emap(Amount.parse)

  given Encoder[Amount] =
    Encoder.encodeString.contramap[Amount](_.show)

  given Codec[Amount] = Codec.implied
