import React, { useRef, useEffect } from 'react';
import { MeasurementUnit } from '../../types';

interface RulerCanvasProps {
  pixelsPerMm: number;
  pixelsPerInch: number;
  scrollOffsetPx: number;
  caliper1Pos: number;
  caliper2Pos: number;
  isLandscape: boolean;
  isSingleMode: boolean;
  is2DMode: boolean;
  boxWidthPx: number;
  boxHeightPx: number;
  indentFromEdgePx: number;
  measurementUnit: MeasurementUnit;
}

export const RulerCanvas: React.FC<RulerCanvasProps> = ({
  pixelsPerMm,
  pixelsPerInch,
  scrollOffsetPx,
  caliper1Pos,
  caliper2Pos,
  isLandscape,
  isSingleMode,
  is2DMode,
  boxWidthPx,
  boxHeightPx,
  indentFromEdgePx,
  measurementUnit,
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    // Handle high DPI / Retina displays
    const dpr = window.devicePixelRatio || 1;
    const rect = canvas.getBoundingClientRect();
    const width = rect.width;
    const height = rect.height;

    canvas.width = width * dpr;
    canvas.height = height * dpr;
    ctx.scale(dpr, dpr);

    // Color definitions
    const surfaceColor = '#1a1815';
    const primaryColor = '#3fb68d';
    const subtleTickColor = 'rgba(73, 74, 74, 0.65)';
    const onSurfaceColor = '#f4f4f1';
    const accentCaliperRose = '#c59292';
    const activeZoneAlpha = 'rgba(63, 182, 141, 0.18)';

    // Clear background
    ctx.fillStyle = surfaceColor;
    ctx.fillRect(0, 0, width, height);

    // Tick lengths
    const metricTickShort = 10;
    const metricTickMedium = 18;
    const metricTickLong = 28;

    const imperialTick16th = 8;
    const imperialTick8th = 14;
    const imperialTickQuarter = 20;
    const imperialTickHalf = 26;
    const imperialTickInch = 32;

    if (isLandscape) {
      // =====================================================================
      // LANDSCAPE RULER DRAWING (Horizontal top & bottom scales)
      // =====================================================================
      const startX = indentFromEdgePx + scrollOffsetPx;

      // Active measurement zone fill
      if (is2DMode) {
        const boxX = (width - boxWidthPx) / 2;
        const boxY = (height - boxHeightPx) / 2;
        ctx.fillStyle = activeZoneAlpha;
        ctx.fillRect(boxX, boxY, boxWidthPx, boxHeightPx);
        ctx.strokeStyle = primaryColor;
        ctx.lineWidth = 2;
        ctx.strokeRect(boxX, boxY, boxWidthPx, boxHeightPx);
      } else {
        const spanStart = isSingleMode ? indentFromEdgePx : Math.min(caliper1Pos, caliper2Pos);
        const spanEnd = isSingleMode ? caliper2Pos : Math.max(caliper1Pos, caliper2Pos);
        const spanWidth = Math.max(0, spanEnd - spanStart);

        ctx.fillStyle = activeZoneAlpha;
        ctx.fillRect(spanStart, 0, spanWidth, height);
      }

      // Gutter background strips
      const gutterH = 46;
      ctx.fillStyle = 'rgba(63, 182, 141, 0.05)';
      ctx.fillRect(0, 0, width, gutterH);
      ctx.fillRect(0, height - gutterH, width, gutterH);

      // Case indent guide line if active
      if (indentFromEdgePx > 0) {
        ctx.strokeStyle = accentCaliperRose;
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.moveTo(indentFromEdgePx, 0);
        ctx.lineTo(indentFromEdgePx, height);
        ctx.stroke();
      }

      // Fonts
      ctx.font = 'bold 11px monospace';
      ctx.textAlign = 'center';

      // TOP SCALE
      const topIsImperial = measurementUnit === 'IMPERIAL';
      if (topIsImperial && pixelsPerInch > 0) {
        const sixteenthPx = pixelsPerInch / 16.0;
        const max16th = Math.ceil((width - startX) / sixteenthPx) + 1;
        for (let i = 0; i <= max16th; i++) {
          const x = startX + i * sixteenthPx;
          if (x < indentFromEdgePx || x > width + 20) continue;

          const isInch = i % 16 === 0;
          const isHalf = i % 8 === 0 && !isInch;
          const isQuarter = i % 4 === 0 && !isHalf && !isInch;
          const isEighth = i % 2 === 0 && !isQuarter && !isHalf && !isInch;

          const tickLen = isInch
            ? imperialTickInch
            : isHalf
            ? imperialTickHalf
            : isQuarter
            ? imperialTickQuarter
            : isEighth
            ? imperialTick8th
            : imperialTick16th;

          ctx.strokeStyle = isInch ? primaryColor : subtleTickColor;
          ctx.lineWidth = isInch ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(x, 0);
          ctx.lineTo(x, tickLen);
          ctx.stroke();

          if (isInch) {
            ctx.fillStyle = onSurfaceColor;
            ctx.fillText(`${i / 16}`, x, tickLen + 14);
          }
        }
      } else if (pixelsPerMm > 0) {
        const maxMm = Math.ceil((width - startX) / pixelsPerMm) + 1;
        for (let mm = 0; mm <= maxMm; mm++) {
          const x = startX + mm * pixelsPerMm;
          if (x < indentFromEdgePx || x > width + 20) continue;

          const isCm = mm % 10 === 0;
          const isHalfCm = mm % 5 === 0 && !isCm;
          const tickLen = isCm ? metricTickLong : isHalfCm ? metricTickMedium : metricTickShort;

          ctx.strokeStyle = isCm ? primaryColor : subtleTickColor;
          ctx.lineWidth = isCm ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(x, 0);
          ctx.lineTo(x, tickLen);
          ctx.stroke();

          if (isCm) {
            ctx.fillStyle = onSurfaceColor;
            ctx.fillText(`${mm / 10}`, x, tickLen + 14);
          }
        }
      }

      // BOTTOM SCALE
      const bottomIsImperial = measurementUnit !== 'METRIC';
      if (bottomIsImperial && pixelsPerInch > 0) {
        const sixteenthPx = pixelsPerInch / 16.0;
        const max16th = Math.ceil((width - startX) / sixteenthPx) + 1;
        for (let i = 0; i <= max16th; i++) {
          const x = startX + i * sixteenthPx;
          if (x < indentFromEdgePx || x > width + 20) continue;

          const isInch = i % 16 === 0;
          const isHalf = i % 8 === 0 && !isInch;
          const isQuarter = i % 4 === 0 && !isHalf && !isInch;
          const isEighth = i % 2 === 0 && !isQuarter && !isHalf && !isInch;

          const tickLen = isInch
            ? imperialTickInch
            : isHalf
            ? imperialTickHalf
            : isQuarter
            ? imperialTickQuarter
            : isEighth
            ? imperialTick8th
            : imperialTick16th;

          ctx.strokeStyle = isInch ? primaryColor : subtleTickColor;
          ctx.lineWidth = isInch ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(x, height);
          ctx.lineTo(x, height - tickLen);
          ctx.stroke();

          if (isInch) {
            ctx.fillStyle = onSurfaceColor;
            ctx.fillText(`${i / 16}`, x, height - tickLen - 6);
          }
        }
      } else if (pixelsPerMm > 0) {
        const maxMm = Math.ceil((width - startX) / pixelsPerMm) + 1;
        for (let mm = 0; mm <= maxMm; mm++) {
          const x = startX + mm * pixelsPerMm;
          if (x < indentFromEdgePx || x > width + 20) continue;

          const isCm = mm % 10 === 0;
          const isHalfCm = mm % 5 === 0 && !isCm;
          const tickLen = isCm ? metricTickLong : isHalfCm ? metricTickMedium : metricTickShort;

          ctx.strokeStyle = isCm ? primaryColor : subtleTickColor;
          ctx.lineWidth = isCm ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(x, height);
          ctx.lineTo(x, height - tickLen);
          ctx.stroke();

          if (isCm) {
            ctx.fillStyle = onSurfaceColor;
            ctx.fillText(`${mm / 10}`, x, height - tickLen - 6);
          }
        }
      }
    } else {
      // =====================================================================
      // PORTRAIT RULER DRAWING (Vertical left & right scales)
      // =====================================================================
      const startY = indentFromEdgePx + scrollOffsetPx;

      // Active measurement zone fill
      if (is2DMode) {
        const boxX = (width - boxWidthPx) / 2;
        const boxY = (height - boxHeightPx) / 2;
        ctx.fillStyle = activeZoneAlpha;
        ctx.fillRect(boxX, boxY, boxWidthPx, boxHeightPx);
        ctx.strokeStyle = primaryColor;
        ctx.lineWidth = 2;
        ctx.strokeRect(boxX, boxY, boxWidthPx, boxHeightPx);
      } else {
        const spanStart = isSingleMode ? indentFromEdgePx : Math.min(caliper1Pos, caliper2Pos);
        const spanEnd = isSingleMode ? caliper2Pos : Math.max(caliper1Pos, caliper2Pos);
        const spanHeight = Math.max(0, spanEnd - spanStart);

        ctx.fillStyle = activeZoneAlpha;
        ctx.fillRect(0, spanStart, width, spanHeight);
      }

      // Gutter background strips
      const gutterW = 50;
      ctx.fillStyle = 'rgba(63, 182, 141, 0.05)';
      ctx.fillRect(0, 0, gutterW, height);
      ctx.fillRect(width - gutterW, 0, gutterW, height);

      // Case indent guide line
      if (indentFromEdgePx > 0) {
        ctx.strokeStyle = accentCaliperRose;
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.moveTo(0, indentFromEdgePx);
        ctx.lineTo(width, indentFromEdgePx);
        ctx.stroke();
      }

      // LEFT SCALE (Metric mm / cm)
      ctx.font = 'bold 11px monospace';
      if (pixelsPerMm > 0) {
        const maxMm = Math.ceil((height - startY) / pixelsPerMm) + 1;
        for (let mm = 0; mm <= maxMm; mm++) {
          const y = startY + mm * pixelsPerMm;
          if (y < indentFromEdgePx || y > height + 20) continue;

          const isCm = mm % 10 === 0;
          const isHalfCm = mm % 5 === 0 && !isCm;
          const tickLen = isCm ? metricTickLong : isHalfCm ? metricTickMedium : metricTickShort;

          ctx.strokeStyle = isCm ? primaryColor : subtleTickColor;
          ctx.lineWidth = isCm ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(0, y);
          ctx.lineTo(tickLen, y);
          ctx.stroke();

          if (isCm) {
            ctx.fillStyle = onSurfaceColor;
            ctx.textAlign = 'left';
            ctx.fillText(`${mm / 10}`, tickLen + 6, y + 4);
          }
        }
      }

      // RIGHT SCALE (Imperial 1/16")
      if (pixelsPerInch > 0) {
        const sixteenthPx = pixelsPerInch / 16.0;
        const max16th = Math.ceil((height - startY) / sixteenthPx) + 1;
        for (let i = 0; i <= max16th; i++) {
          const y = startY + i * sixteenthPx;
          if (y < indentFromEdgePx || y > height + 20) continue;

          const isInch = i % 16 === 0;
          const isHalf = i % 8 === 0 && !isInch;
          const isQuarter = i % 4 === 0 && !isHalf && !isInch;
          const isEighth = i % 2 === 0 && !isQuarter && !isHalf && !isInch;

          const tickLen = isInch
            ? imperialTickInch
            : isHalf
            ? imperialTickHalf
            : isQuarter
            ? imperialTickQuarter
            : isEighth
            ? imperialTick8th
            : imperialTick16th;

          ctx.strokeStyle = isInch ? accentCaliperRose : subtleTickColor;
          ctx.lineWidth = isInch ? 2 : 1;
          ctx.beginPath();
          ctx.moveTo(width, y);
          ctx.lineTo(width - tickLen, y);
          ctx.stroke();

          if (isInch) {
            ctx.fillStyle = onSurfaceColor;
            ctx.textAlign = 'right';
            ctx.fillText(`${i / 16}"`, width - tickLen - 6, y + 4);
          }
        }
      }
    }
  }, [
    pixelsPerMm,
    pixelsPerInch,
    scrollOffsetPx,
    caliper1Pos,
    caliper2Pos,
    isLandscape,
    isSingleMode,
    is2DMode,
    boxWidthPx,
    boxHeightPx,
    indentFromEdgePx,
    measurementUnit,
  ]);

  return <canvas ref={canvasRef} className="absolute inset-0 w-full h-full block" />;
};
