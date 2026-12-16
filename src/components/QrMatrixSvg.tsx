import React, { useMemo } from 'react';

interface QrMatrixSvgProps {
  value: string;
  size?: number;
  className?: string;
}

export const QrMatrixSvg: React.FC<QrMatrixSvgProps> = ({
  value,
  size = 76,
  className = '',
}) => {
  const cells = useMemo(() => {
    const grid = 21;
    let seed = 0;
    for (let i = 0; i < value.length; i++) {
      seed = (seed * 31 + value.charCodeAt(i)) >>> 0;
    }

    const isFinder = (r: number, c: number) => {
      const topLeft = r < 7 && c < 7;
      const topRight = r < 7 && c >= grid - 7;
      const bottomLeft = r >= grid - 7 && c < 7;
      return topLeft || topRight || bottomLeft;
    };

    const finderPixel = (r: number, c: number, r0: number, c0: number) => {
      const dr = r - r0;
      const dc = c - c0;
      if (dr === 0 || dr === 6 || dc === 0 || dc === 6) return true;
      if (dr >= 2 && dr <= 4 && dc >= 2 && dc <= 4) return true;
      return false;
    };

    const matrix: boolean[][] = [];
    for (let r = 0; r < grid; r++) {
      const row: boolean[] = [];
      for (let c = 0; c < grid; c++) {
        if (r < 7 && c < 7) {
          row.push(finderPixel(r, c, 0, 0));
        } else if (r < 7 && c >= grid - 7) {
          row.push(finderPixel(r, c, 0, grid - 7));
        } else if (r >= grid - 7 && c < 7) {
          row.push(finderPixel(r, c, grid - 7, 0));
        } else if (isFinder(r, c)) {
          row.push(false);
        } else {
          seed = (seed * 1664525 + 1013904223) >>> 0;
          row.push((seed & 1) === 1);
        }
      }
      matrix.push(row);
    }
    return matrix;
  }, [value]);

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 21 21"
      shapeRendering="crispEdges"
      className={className}
      role="img"
      aria-label={`Kode QR ${value}`}
    >
      <rect width="21" height="21" fill="#FFFFFF" />
      {cells.map((row, r) =>
        row.map((filled, c) =>
          filled ? <rect key={`${r}-${c}`} x={c} y={r} width={1} height={1} fill="#141313" /> : null
        )
      )}
    </svg>
  );
};
