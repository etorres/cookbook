package es.eriktorr
package common.types

import cats.implicits.{catsSyntaxEither, catsSyntaxEitherId}
import io.circe.{Codec, Decoder, Encoder}

import scala.concurrent.duration.{Duration, FiniteDuration}

trait DurationRefinements:
  extension [A <: FiniteDuration](codec: Codec.type)
    def fromRefinedDuration(
        builder: FiniteDuration => Either[RefinedError, A],
    ): Codec[A] =
      Codec.from(
        Decoder.decodeString.emap: value =>
          toFiniteDuration(value).flatMap: duration =>
            builder(duration).leftMap(_.message),
        Encoder.encodeString.contramap[A](_.toString),
      )

  private def toFiniteDuration(value: String) =
    Duration(value) match
      case duration: FiniteDuration => duration.asRight
      case _ => s"Text '$value' cannot be parsed to a FiniteDuration".asLeft
