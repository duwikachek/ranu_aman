---
name: "CamBekas Obsidian Monochrome"
description: "Sistem desain monokrom mewah bernuansa obsidian dan platinum untuk aplikasi pemantau CCTV dari HP Android bekas."
---

## Overview

CamBekas mengubah HP Android bekas menjadi sistem pengawasan rumah dan usaha yang andal, tenang, dan berkelas. Alih-alih tampilan utilitas yang ramai atau penuh warna mencolok, sistem desain ini mengusung **Monokrom Mewah (Obsidian & Platinum)** yang terinspirasi dari instrumen optik presisi dan perangkat audio kelas atas.

Antarmuka mengutamakan kejelasan umpan video langsung, keterbacaan metrik perangkat (baterai, sinyal, suhu) dalam sekali lirik, serta hirarki tipografi yang tegas. Secara bawaan aplikasi tampil dalam **mode gelap obsidian** agar pratinjau kamera tampil kontras tanpa menyilaukan mata di malam hari, dengan dukungan penuh mode terang alabaster yang bersih.

## Colors

Palet warna dibangun di atas spektrum akromatik netral dari obsidian pekat hingga platinum terang. Warna berstatus semantik (`error`, `success`, `warning`) hanya dipakai secara hemat untuk indikator status perangkat (online, rekaman aktif, peringatan baterai/suhu) dan tidak pernah digunakan sebagai dekorasi.

- **Primary:** Platinum perak (`#C8C5CA` pada mode gelap, `#000000` pada mode terang) untuk tombol aksi utama dan elemen fokus.
- **Surface & Containers:** Lapisan tonal obsidian (`#141313` hingga `#353435`) menggantikan bayangan tebal untuk memisahkan kartu kamera dan panel kontrol.
- **Outline Variant:** Garis tipis berkapasitas rendah (`#47464B` pada mode gelap) sebagai pembatas arsitektural yang halus.

```yaml
colors:
  success: "#22C55E"
  warning: "#F59E0B"
  light:
    primary: "#000000"
    on-primary: "#FFFFFF"
    primary-container: "#1B1B1E"
    on-primary-container: "#858387"
    secondary: "#5F5E5F"
    on-secondary: "#FFFFFF"
    secondary-container: "#E5E1E3"
    on-secondary-container: "#656465"
    tertiary: "#000000"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#1D1B16"
    on-tertiary-container: "#88837C"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#FDF8F8"
    on-background: "#1C1B1C"
    surface: "#FDF8F8"
    surface-dim: "#DDD9D9"
    surface-bright: "#FDF8F8"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F7F3F2"
    surface-container: "#F1EDED"
    surface-container-high: "#EBE7E7"
    surface-container-highest: "#E5E2E1"
    on-surface: "#1C1B1C"
    surface-variant: "#E4E1E7"
    on-surface-variant: "#47464B"
    outline: "#77767B"
    outline-variant: "#C8C5CB"
    inverse-surface: "#313030"
    inverse-on-surface: "#F4F0EF"
    inverse-primary: "#C8C5CA"
  dark:
    primary: "#C8C5CA"
    on-primary: "#303033"
    primary-container: "#18181B"
    on-primary-container: "#828184"
    secondary: "#C9C6C7"
    on-secondary: "#313031"
    secondary-container: "#474648"
    on-secondary-container: "#B7B4B6"
    tertiary: "#CBC6BD"
    on-tertiary: "#33302A"
    tertiary-container: "#1A1813"
    on-tertiary-container: "#85817A"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#141313"
    on-background: "#E5E2E1"
    surface: "#141313"
    surface-dim: "#141313"
    surface-bright: "#3A3939"
    surface-container-lowest: "#0E0E0E"
    surface-container-low: "#1C1B1C"
    surface-container: "#201F20"
    surface-container-high: "#2B2A2A"
    surface-container-highest: "#353435"
    on-surface: "#E5E2E1"
    surface-variant: "#47464B"
    on-surface-variant: "#C8C5CB"
    outline: "#919095"
    outline-variant: "#47464B"
    inverse-surface: "#E5E2E1"
    inverse-on-surface: "#313030"
    inverse-primary: "#5F5E61"
```

## Typography

Tipografi memadukan **Red Hat Display** untuk judul yang berkarakter arsitektural, **Commissioner** untuk teks antarmuka yang bersih dan mudah dipindai, serta **Spline Sans Mono** untuk stempel waktu, persentase baterai, resolusi video, dan kode perangkat. Angka dan stempel waktu wajib menggunakan `tabular-nums`.

```yaml
typography:
  display-lg:
    fontFamily: "Red Hat Display"
    fontSize: 40px
    fontWeight: 600
    lineHeight: 46px
    letterSpacing: -0.75px
  display-lg-mobile:
    fontFamily: "Red Hat Display"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.5px
  headline-lg:
    fontFamily: "Red Hat Display"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.4px
  headline-lg-mobile:
    fontFamily: "Red Hat Display"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: -0.25px
  headline-sm:
    fontFamily: "Red Hat Display"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.15px
  title-md:
    fontFamily: "Commissioner"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Commissioner"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Commissioner"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Commissioner"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.2px
  mono-sm:
    fontFamily: "Spline Sans Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.25px
```

## Layout & Spacing

Tata letak menggunakan **Fluid Grid** satu kolom pada perangkat seluler (`390px`) dengan margin tepi `20px` dan jarak antar-kartu `16px`. Skala jarak berbasis kelipatan `4px` dan `8px` menjaga ritme visual yang lapang agar setiap pratinjau kamera memiliki ruang bernapas.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  page-margin: 20px
  section: 32px
```

## Elevation & Depth

Hierarki kedalaman dicapai melalui **lapisan tonal (tonal layers)** dan **garis batas kontras rendah (low-contrast hairline outlines)** tanpa bayangan berat atau efek blur kaca yang berlebihan. Permukaan dasar (`surface`) naik secara bertahap ke `surface-container-low` dan `surface-container` untuk kartu kamera, dengan batas `1px` `outline-variant` agar tepian kartu terasa presisi seperti bingkai kamera.

## Shapes

Sudut membulat dirancang tegas namun halus: kartu kamera menggunakan radius `16px` (`lg`), tombol dan kontrol menggunakan `12px` (`md`) atau kapsul penuh (`full`) untuk tombol aksi utama dan lencana status langsung.

```yaml
rounded:
  sm: 6px
  DEFAULT: 10px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Gerakan terasa cepat, presisi, dan terkendali—menyerupai klik mekanis lensa kamera. Perubahan status tombol dan sakelar berlangsung instan (`100ms`), sementara transisi panel atau dialog masuk melambat secara halus (`220ms`). Tidak ada animasi dekoratif yang berulang terus-menerus kecuali indikator rekaman aktif bila diperlukan.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Bahasa antarmuka menggunakan **Bahasa Indonesia** yang ringkas, tenang, dan teknis namun mudah dipahami pemilik rumah maupun UMKM.

- **Nada bicara:** Profesional, tenang, langsung pada inti informasi. Hindari istilah pemasaran yang berlebihan.
- **Kapitalisasi:** *Sentence case* untuk judul layar, label tombol, dan status; singkatan teknis tetap kapital (HD, QR, RTSP, Wi-Fi, 4G).
- **Label aksi:** Gunakan kata kerja yang jelas hasilnya (`Tambah Kamera`, `Tahan untuk Bicara`, `Putar Rekaman`, `Beralih ke Mode Kamera`).
- **Format angka & waktu:** Gunakan angka tabular untuk baterai (`86%`), suhu (`34°C`), resolusi (`720p`), dan stempel waktu relatif (`Baru saja`, `2 mnt lalu`, `14:32 WIB`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
