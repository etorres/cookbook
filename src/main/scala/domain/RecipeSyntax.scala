package es.eriktorr
package domain

import scala.concurrent.duration.FiniteDuration

extension (s: String) def toTitle: Recipe.Title = Recipe.Title(s)

extension (d: FiniteDuration)
  def toPreparationTime: Recipe.PreparationTime = Recipe.PreparationTime(d)

  def toCookTime: Recipe.CookTime = Recipe.CookTime(d)

extension (n: Int) def servings: Recipe.Servings = Recipe.Servings(n)

extension (stringContext: StringContext)
  def step(args: Any*): Recipe.Step =
    Recipe.Step(stringContext.s(args*))
