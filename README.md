# Living Data Garden ⚘.⋆˚࿔ ✽
An IoT- and AI-enabled affective data visualization system across phygital and digital interfaces. It translates invisible real-time metrics—air quality, water use, and energy consumption—into a living, interactive garden you can see and feel, where healthy conditions help flowers bloom and environmental stress causes them to wilt.

It is part of a phygital public-space experience inspired by Mérida's seasonal flower exhibition (*El Paseo de las Flores*). Designed as a three-station ecosystem.

✿ Alongside support for backend environmental data and physical hardware interaction, this repository holds the digital interface for **Living Data Garden**—built to connect with a physical garden setup so people can view the garden state and interact with its environmental data across both.

## Research Artifact
**Living Data Garden** doubles as a Research through Design (RtD) artifact grounded in Informatics, Human-Computer Interaction (HCI), and Human-Information Interaction (HII). It investigates how people perceive, make sense of, and collaboratively engage with environmental information in shared public spaces. (It will be adapted.)

## Categories
Data Visualization,Illustration, Motion Graphics,Front-End Development,Physical Computing,AI

## Read the case study
https://readymag.website/u1098496475/5404817/welcometothegarden/

𖡼.𖤣 𖥧 𖡼.𖤣𖥧 . 𖡼.𖤣 𖥧 𖡼.𖤣 𖥧

## Status
Early stage. The app now has the visual interface, navigation and live data (Open-Meteo). Forecasting and AI features are still being drafted, not built yet.

## Screens
1. **Loading**: logo and tagline, then moves to Home automatically
2. **Home**: the garden with the three flowers
3. **Dashboard**: environmental readings for the monitored location

Flow: Loading → Home ⇄ Dashboard

<img width="1293" height="854" alt="image" src="https://github.com/user-attachments/assets/13b4d020-b749-4081-bc09-b53eda6eab0c" />

## Concept ✽ ✽ ✽
- One flower per data type (air, water, energy/light)
- Three illustrated states per flower: wilted, stressed, bloom
- Monitors one fixed location (a school, workplace or community), not arbitrary user locations

## Tech 
- Kotlin + Jetpack Compose
- Min SDK: API 24
- Design and prototype in Figma
- Font: CS Sullivan Pixel
- Live data: Open-Meteo (free, no API key)
- Kotlin coroutines + ViewModel

## How the flowers grow ✿
- Air flower → air quality (US AQI)
- Water flower → soil moisture
- Energy/light flower → sunlight

All three read from Open-Meteo. More in [docs/DATA.md](docs/DATA.md)

## Just Getting started ⸙ ˚࿔
