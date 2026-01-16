package es.eriktorr
package common.types

import cats.implicits.catsSyntaxEither
import io.circe.{Codec, Decoder, Encoder}

trait NumberRefinements:
  extension [A <: Double](codec: Codec.type)
    def fromRefinedDouble(
        builder: Double => Either[RefinedError, A],
    ): Codec[A] =
      Codec.from(
        Decoder.decodeDouble.emap: value =>
          builder(value).leftMap(_.getMessage),
        Encoder.encodeDouble.contramap[A](identity),
      )

  extension [A <: Int](codec: Codec.type)
    def fromRefinedInt(
        builder: Int => Either[RefinedError, A],
    ): Codec[A] =
      Codec.from(
        Decoder.decodeInt.emap: value =>
          builder(value).leftMap(_.getMessage),
        Encoder.encodeInt.contramap[A](identity),
      )
