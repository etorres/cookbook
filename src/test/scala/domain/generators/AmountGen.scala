package es.eriktorr
package domain.generators

import domain.Amount

import cats.implicits.catsSyntaxTuple2Semigroupal
import org.scalacheck.Gen
import org.scalacheck.cats.implicits.given

object AmountGen:
  private val valueGen =
    val range = Amount.Value.range
    Gen
      .choose(range.start, range.end)
      .map(Amount.Value.apply)

  private val unitGen =
    Gen.oneOf(Amount.MeasurementUnit.values.toSeq)

  def amountGen(
      valueGen: Gen[Amount.Value] = valueGen,
      unitGen: Gen[Amount.MeasurementUnit] = unitGen,
  ): Gen[Amount] =
    (
      valueGen,
      unitGen,
    ).mapN(Amount.apply)
