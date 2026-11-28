
import React from "react";

/**
 * Optional React badge for a future React-based Manto interface.
 * The current static website does not require React or this component.
 */
export default function MantoBadge() {
  return (
    <span className="manto-badge" role="status">
      <span aria-hidden="true">●</span> MANTO
    </span>
  );
}
