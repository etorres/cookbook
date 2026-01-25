package es.eriktorr
package domain

extension (stringContext: StringContext)
  def item(args: Any*): Ingredient.Item =
    Ingredient.Item(stringContext.s(args*))
