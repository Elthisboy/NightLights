/**
 * Deja listo el directorio de la prueba en el juego (runClientTest): borra el
 * mundo, las capturas y los resultados de la vuelta anterior, y saltea la
 * bienvenida de accesibilidad, que si no tapa la pantalla de titulo.
 */
class SmokeTestRun {
    static void prepare(File dir, boolean showcase = false) {
        new File(dir, 'saves/NightLightsTest').deleteDir()
        new File(dir, 'screenshots').deleteDir()
        new File(dir, 'nightlights_gametest.txt').delete()
        def options = new File(dir, 'options.txt')
        dir.mkdirs()
        def fixed = [onboardAccessibility: 'false', joinedFirstServer: 'true', tutorialStep: 'none']
        if (showcase) {
            // Galeria: capturas grandes y sin pausa si la ventana pierde el foco
            fixed += [overrideWidth: '1920', overrideHeight: '1080', pauseOnLostFocus: 'false', chatVisibility: '2']
        }
        def lines = options.exists() ? options.readLines().findAll { l -> !fixed.keySet().any { l.startsWith(it + ':') } } : []
        options.text = (lines + fixed.collect { k, v -> "${k}:${v}" }).join('\n') + '\n'
    }
}
