package es.eriktorr
package domain

import domain.Amount.MeasurementUnit.*
import domain.Amount.Value

import scala.compiletime.error

extension (n: Int)
  inline def cup: Amount =
    inline if n == 1 then Amount(Value(1.0d), Cup)
    else error("Use 'cups' for values other than 1")
  inline def cups: Amount =
    inline if n != 1 then Amount(Value(n.toDouble), Cup)
    else error("Use 'cup' for value 1")
  def large: Amount = Amount(Value(n.toDouble), Large)
  inline def tablespoon: Amount =
    inline if n == 1 then Amount(Value(1.0d), Tablespoon)
    else error("Use 'tablespoons' for values other than 1")
  inline def tablespoons: Amount =
    inline if n != 1 then Amount(Value(n.toDouble), Tablespoon)
    else error("Use 'tablespoon' for value 1")

extension (n: Double)
  inline def cup: Amount =
    inline if n == 1 then Amount(Value(1.0d), Cup)
    else error("Use 'cups' for values other than 1")
  inline def cups: Amount =
    inline if n != 1 then Amount(Value(n), Cup)
    else error("Use 'cup' for value 1")
  def large: Amount = Amount(Value(n), Large)
  inline def tablespoon: Amount =
    inline if n == 1 then Amount(Value(1.0d), Tablespoon)
    else error("Use 'tablespoons' for values other than 1")
  inline def tablespoons: Amount =
    inline if n != 1 then Amount(Value(n), Tablespoon)
    else error("Use 'tablespoon' for value 1")

extension (amount: Amount)
  def and_a_half: Amount =
    Amount(Value(amount.value + 0.5d), amount.unit)
