plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11"

stonecutter parameters {
    replacements {
        // В 26.1 Transformation потеряла приставку get, а состояния мира переехали в свой пакет.
        string(current.parsed >= "26.1") {
            replace("transformation.getTranslation()", "transformation.translation()")
            replace("renderer.state.CameraRenderState", "renderer.state.level.CameraRenderState")
            replace("renderer.state.LevelRenderState", "renderer.state.level.LevelRenderState")
        }
    }
}
