package es.eriktorr
package domain

import scala.concurrent.duration.FiniteDuration

extension (s: String)
  def toTitle: Recipe.Title = Recipe.Title(s)

  def toStep: Recipe.Step = Recipe.Step(s)

extension (d: FiniteDuration)
  def toPreparationTime: Recipe.PreparationTime = Recipe.PreparationTime(d)

  def toCookTime: Recipe.CookTime = Recipe.CookTime(d)

extension (n: Int) def servings: Recipe.Servings = Recipe.Servings(n)
