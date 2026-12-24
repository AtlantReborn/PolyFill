<div align="center">

<img src="docs/banner.png" alt="PolyFill: серверный интерфейс остаётся на экране с включёнными шейдерами" width="100%">

<br><br>

![Minecraft](https://img.shields.io/badge/Minecraft-1.21_–_26.1-F26A00?style=for-the-badge&labelColor=1C1613)
![Загрузчик](https://img.shields.io/badge/Загрузчик-Fabric-F26A00?style=for-the-badge&labelColor=1C1613)
![Сторона](https://img.shields.io/badge/Сторона-клиент-F26A00?style=for-the-badge&labelColor=1C1613)
[![Лицензия](https://img.shields.io/badge/Лицензия-GPL--3.0-F26A00?style=for-the-badge&labelColor=1C1613)](LICENSE)
[![Сделано с Claude Code](https://img.shields.io/badge/Сделано_с-Claude_Code-F26A00?style=for-the-badge&labelColor=1C1613&logo=claude&logoColor=white)](#как-сделан)

[English](README.md) · **Русский**

[Установка](#установка) · [Вопросы](#вопросы)

</div>

---

У [AtlantWorld](https://atlantworld.com) свой HUD, меню и мини-карта. Стоит включить шейдерпак,
и всё это пропадает с экрана.

**PolyFill возвращает интерфейс**: играй на AtlantWorld с любимыми шейдерами.

## Что это даёт

| | Iris + шейдерпак | Iris + шейдерпак + PolyFill |
|---|:---:|:---:|
| HUD | ✗ | ✓ |
| Меню и предметы в них | ✗ | ✓ |
| Курсор в меню | ✗ | ✓ |
| Мини-карта | ✗ | ✓ |
| Тело игрока в интерфейсе | ✗ | ✓ |
| Фары, неон и мигалки машин | ✗ | ✓ [*](#свет-машин) |

- **Любой шейдерпак.** Подгонки под конкретные нет.
- **Та же картинка.** Туман, свечение и тонирование шейдерпака на интерфейс не попадают.
- **Не отстаёт от сервера.** Новые меню появляются без обновления мода.
- **Не мешает.** Без шейдеров игра выглядит так же, как без мода.

## Установка

1. Поставь [Fabric Loader](https://fabricmc.net/use/installer/) 0.16 или новее.
2. Положи jar под свою версию игры в папку `mods`, рядом с [Iris](https://modrinth.com/mod/iris).

| Minecraft | Файл |
|---|---|
| 1.21, 1.21.1 | `polyfill-…+1.21.1.jar` |
| 1.21.2, 1.21.3 | `polyfill-…+1.21.3.jar` |
| 1.21.4 | `polyfill-…+1.21.4.jar` |
| 1.21.5 | `polyfill-…+1.21.5.jar` |
| 1.21.6, 1.21.7, 1.21.8 | `polyfill-…+1.21.8.jar` |
| 1.21.9, 1.21.10 | `polyfill-…+1.21.10.jar` |
| 1.21.11 | `polyfill-…+1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `polyfill-…+26.1.2.jar` |

Самому PolyFill Fabric API не нужен.

<a id="свет-машин"></a>

> **Свет машин** работает на 1.21, 1.21.1, 1.21.4, 1.21.11 и 26.1. На остальных версиях мод возвращает
> только интерфейс.

## Вопросы

<details>
<summary><b>Нужен ли мод, если я играю без шейдеров?</b></summary>

Нет. Без шейдерпака серверный интерфейс и так работает, мод ничего не меняет.
</details>

<details>
<summary><b>Показывает ли он то, чего сервер не присылал?</b></summary>

Нет. Он возвращает только то, что и так видно без шейдеров: интерфейс сервера и свет машин.
</details>

<details>
<summary><b>Интерфейса всё равно нет. Что проверить?</b></summary>

Проверь, что ресурспак сервера принят и загружен. Если без шейдерпака интерфейс есть, а с ним нет, заведи
[issue](https://github.com/AtlantReborn/PolyFill/issues) с названием шейдерпака и файлом `latest.log`.
</details>

<details>
<summary><b>Работает ли с OptiFine?</b></summary>

Нет, только с Iris.
</details>

## Как сделан

PolyFill делает команда AtlantWorld вместе с нейросетью [Claude Code](https://claude.com/claude-code). Она писала
значительную часть кода и тексты, рисовала логотип и баннер. В коммитах с её участием Claude указан соавтором.

## Лицензия

[GPL-3.0](LICENSE). Название и логотип AtlantWorld принадлежат AtlantWorld.

<sub>Не является официальным продуктом Minecraft. Не связан с Mojang, Microsoft и проектом Iris.</sub>
