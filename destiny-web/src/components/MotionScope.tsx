"use client";

import { LazyMotion, MotionConfig, domAnimation } from "framer-motion";
import type { ReactNode } from "react";

/**
 * Reduced motion is handled here rather than with `initial={reduce ? false : …}`:
 * the server cannot know the visitor's setting, so branching `initial` on it
 * renders different HTML on each side and breaks hydration.
 */
export function MotionScope({ children }: { children: ReactNode }) {
  return (
    <LazyMotion features={domAnimation} strict>
      <MotionConfig reducedMotion="user">{children}</MotionConfig>
    </LazyMotion>
  );
}
