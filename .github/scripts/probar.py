#!/usr/bin/env python3
"""
Prueba automática del juego en un Android virtual (la corre GitHub Actions).

Instala el APK, abre el juego, toca algunos botones y guarda capturas de pantalla
en la carpeta indicada, junto con cualquier error (crash) que aparezca en el log.

Uso: python3 probar.py QuienEsQuien.apk carpeta_capturas
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.sistemasmas.caraacara"
APK, OUT = sys.argv[1], sys.argv[2]
os.makedirs(OUT, exist_ok=True)
pasos = []


def adb(*args, check=False, capture=True):
    r = subprocess.run(["adb", *args], capture_output=capture, text=True, timeout=120)
    if check and r.returncode != 0:
        raise RuntimeError(r.stderr)
    return r.stdout if capture else ""


def captura(nombre):
    ruta = os.path.join(OUT, nombre + ".png")
    with open(ruta, "wb") as f:
        f.write(subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout)
    pasos.append("📸 " + nombre)


def nodos():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("shell", "cat", "/sdcard/ui.xml")
    try:
        return list(ET.fromstring(xml[xml.find("<"):]).iter("node"))
    except Exception:
        return []


def centro(n):
    a, b, c, d = map(int, re.findall(r"\d+", n.get("bounds", "[0,0][0,0]")))
    return (a + c) // 2, (b + d) // 2


def aceptar_respuesta():
    """Toca el botón Aceptar del cartel de respuesta (centrado, sin posición fija)."""
    for y in range(600, 880, 40):
        adb("shell", "input", "tap", "1140", str(y))
        time.sleep(0.4)
    pasos.append("👆 Aceptar respuesta (coordenadas)")


def bajar_fichas():
    """En modo asistido: toca las 24 fichas (solo responden las que hay que bajar)."""
    for y in (117, 351, 585, 819):
        for x in (200, 576, 952, 1328, 1704, 2081):
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(0.25)
    pasos.append("🃏 toqué las 24 fichas")


def habilitado(id_, cuando):
    for n in nodos():
        if n.get("resource-id", "") == f"{PKG}:id/{id_}":
            ok = n.get("enabled") == "true"
            pasos.append(("✅ " if ok else "❌ ") + f"{id_} {'habilitado' if ok else 'BLOQUEADO'} ({cuando})")
            return ok
    pasos.append(f"❓ no encontré {id_} ({cuando})")
    return False


def tocar(id_=None, texto=None, intentos=4):
    """Toca un elemento por resource-id o por texto/descripción. Devuelve True si lo encontró."""
    for _ in range(intentos):
        for n in nodos():
            rid = n.get("resource-id", "")
            txt = (n.get("text", "") + " " + n.get("content-desc", "")).strip()
            if (id_ and rid == f"{PKG}:id/{id_}") or (texto and re.search(texto, txt, re.I)):
                if n.get("bounds") in (None, "[0,0][0,0]"):
                    continue
                x, y = centro(n)
                adb("shell", "input", "tap", str(x), str(y))
                pasos.append(f"👆 {id_ or texto}")
                return True
        time.sleep(1.5)
    pasos.append(f"❌ no encontré {id_ or texto}")
    return False


def visibles(prefijo):
    return [n for n in nodos() if n.get("resource-id", "").startswith(f"{PKG}:id/{prefijo}")]


GUIAS = ["m_elegir", "preguntar", "d_preguntar", "d_intro", "bajar", "responder", "adivinar", "ver_tablero", "modo_fichas", "nivel_2", "nivel_3", "nivel_4", "adivinar_elegir", "menu_inicio", "m_intro", "respuesta", "tablero_rival", "contador", "o_intro", "clasico_listo"]


def guias(vistas):
    """Marca los cartelitos de ayuda como vistos (o los resetea) para que no tapen la prueba."""
    adb("shell", "am", "force-stop", PKG)
    xml = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n"
    if vistas:
        xml += "".join(f'    <boolean name="{g}" value="true" />\n' for g in GUIAS)
    xml += "</map>\n"
    subprocess.run(["adb", "exec-in", "run-as", PKG, "sh", "-c",
                    "mkdir -p shared_prefs && cat > shared_prefs/consejos.xml"],
                   input=xml.encode(), timeout=30)
    pasos.append("💡 guías " + ("marcadas como vistas" if vistas else "reiniciadas"))
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(6)


def reabrir():
    adb("shell", "am", "force-stop", PKG)
    time.sleep(1)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(6)


def poner_espanol():
    """Emulador en español (Argentina), así las capturas sirven para la ficha de Play."""
    adb("root")
    time.sleep(3)
    adb("wait-for-device")
    adb("shell", "setprop persist.sys.locale es-AR; setprop ctl.restart zygote")
    time.sleep(5)
    adb("wait-for-device")
    for _ in range(60):
        r = subprocess.run(["adb", "shell", "getprop", "sys.boot_completed"], capture_output=True, text=True)
        if r.stdout.strip() == "1":
            break
        time.sleep(2)
    time.sleep(8)
    r = subprocess.run(["adb", "shell", "getprop", "persist.sys.locale"], capture_output=True, text=True)
    pasos.append("🌎 idioma: " + r.stdout.strip())


def main():
    try:
        poner_espanol()
    except Exception as e:
        pasos.append(f"⚠️ no pude poner español: {e}")
    adb("install", "-r", APK, check=True)
    adb("logcat", "-c")
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(8)
    # Primera vez: regalo de bienvenida
    captura("00_regalo")
    adb("shell", "input", "tap", "1139", "747")  # botón "¡Genial!"
    time.sleep(1.5)
    captura("01_menu")
    # Los cartelitos de la primera partida se prueban aparte, al final
    guias(vistas=True)

    if tocar(id_="btnMonedas"):  # trofeo = estadísticas
        time.sleep(2)
        captura("02_estadisticas")
        reabrir()

    if tocar(id_="btnOpciones"):
        time.sleep(2)
        captura("03_opciones")
        reabrir()


    if tocar(id_="btnMisiones"):
        time.sleep(2)
        captura("03g_misiones")
        reabrir()
    if tocar(id_="btnAyuda"):
        time.sleep(2)
        captura("03e_como_jugar")
        reabrir()
    if tocar(id_="btnInfo"):
        time.sleep(2)
        captura("03f_info")
        reabrir()

    if tocar(id_="btnMiTablero"):
        time.sleep(3)
        captura("03b_mi_tablero")
        # primera ficha (arriba a la izquierda)
        tam = adb("shell", "wm", "size").strip().split()[-1].split("x")
        w, h = int(tam[0]), int(tam[1])
        if w < h:
            w, h = h, w
        adb("shell", "input", "tap", str(int(w * 0.09)), str(int(h * 0.30)))
        time.sleep(2)
        captura("03c_editar_personaje")
        # Comprar el tablero con fotos (con el regalo alcanza) y abrir el editor
        adb("shell", "input", "tap", "1275", "752")
        time.sleep(2)
        adb("shell", "input", "tap", str(int(w * 0.09)), str(int(h * 0.30)))
        time.sleep(2)
        captura("03d_editor_con_nombre")
        reabrir()

    tocar(id_="tarjeta1")
    time.sleep(5)
    captura("04_elegir_personaje")
    if not tocar(id_="btnAceptar", intentos=1):
        # el diálogo no lo ve uiautomator: botón ACEPTAR por coordenadas
        adb("shell", "input", "tap", "1138", "714")
        pasos.append("👆 Aceptar (coordenadas)")
    time.sleep(3)
    captura("05_tablero")
    # Bloquear y desbloquear el teléfono: la partida tiene que seguir igual
    adb("shell", "input", "keyevent", "26"); time.sleep(3)
    adb("shell", "input", "keyevent", "26"); time.sleep(2)
    adb("shell", "wm", "dismiss-keyguard"); time.sleep(3)
    captura("05a_tras_bloqueo")
    # Cartel de abandonar (botón atrás): tiene que salir centrado
    adb("shell", "input", "keyevent", "4"); time.sleep(2)
    captura("05c_abandonar")
    tocar(id_="btnNo"); time.sleep(1)
    # Doble toque rápido en Preguntar: solo se tiene que abrir una vez
    if tocar(id_="btnPreguntar", intentos=1):
        tocar(id_="btnPreguntar", intentos=1)
        time.sleep(2)
        captura("05b_doble_preguntar")
        reabrir()
        tocar(id_="tarjeta1"); time.sleep(5)
        adb("shell", "input", "tap", "1138", "714"); time.sleep(3)

    for ronda in range(1, 4):
        if not tocar(id_="btnPreguntar"):
            break
        time.sleep(2)
        captura(f"06_r{ronda}_preguntas")
        preguntas = [n for n in visibles("pregunta") if re.fullmatch(rf"{PKG}:id/pregunta\d+", n.get("resource-id", ""))]
        if not preguntas:
            pasos.append("❌ no hay preguntas visibles")
            break
        x, y = centro(preguntas[0])
        adb("shell", "input", "tap", str(x), str(y))
        time.sleep(2)
        captura(f"07_r{ronda}_respuesta")
        tocar(id_="btnAceptar")
        time.sleep(14)  # giro de fichas + turno de la máquina
        captura(f"08_r{ronda}_turno_maquina")
        if tocar(id_="btnSi", intentos=2) or tocar(id_="btnNo", intentos=1):
            time.sleep(5)
        captura(f"09_r{ronda}_vuelve_turno")

    if tocar(id_="btnMonedas"):  # en la partida = historial
        time.sleep(2)
        captura("10_historial")

    # Pantalla del modo online
    adb("root"); time.sleep(3)
    adb("shell", "am", "start", "-n", "com.sistemasmas.caraacara/com.sistemasmas.quienesquien.activity.JuegoOnline")
    time.sleep(4)
    captura("11_online")
    tocar(id_="btnUnirme")
    time.sleep(1)
    captura("12_online_error")

    reabrir()
    if tocar(id_="tarjeta3"):
        time.sleep(2)
        captura("13_libre_tableros")
    reabrir()
    if tocar(id_="tarjetaDiario"):
        time.sleep(5)
        captura("15_diario")
        if tocar(id_="btnPreguntar", intentos=1):
            time.sleep(2)
            captura("15b_diario_preguntas")
            # Hacer una pregunta, salir, volver a entrar y hacer otra: Preguntar tiene que seguir activo
            if True:
                # Los diálogos no aparecen en uiautomator: se toca por coordenadas
                adb("shell", "input", "tap", "393", "260")  # "Hombre"
                time.sleep(2)
                captura("15b2_diario_respuesta")
                aceptar_respuesta()
                time.sleep(3)
                bajar_fichas()
                time.sleep(4)
                habilitado("btnPreguntar", "diario tras 1ra pregunta")
                reabrir()
                if tocar(id_="tarjetaDiario"):
                    time.sleep(7)
                    if tocar(id_="btnPreguntar", intentos=2):
                        time.sleep(2)
                        adb("shell", "input", "tap", "1607", "725")  # "Lentes"
                        time.sleep(2)
                        aceptar_respuesta()
                        time.sleep(3)
                        bajar_fichas()
                        time.sleep(4)
                        captura("15c_diario_retomado")
                        habilitado("btnPreguntar", "diario retomado tras otra pregunta")
    reabrir()
    if tocar(id_="tarjeta2"):
        time.sleep(2)
        captura("14_online_opciones")

    # Adivinar apenas empieza la partida (antes de preguntar nada)
    reabrir()
    if tocar(id_="tarjeta1"):
        time.sleep(4)
        adb("shell", "input", "tap", "1140", "717")  # ACEPTAR personaje
        time.sleep(4)
        if tocar(id_="btnAdivinar", intentos=2):
            time.sleep(2)
            adb("shell", "input", "tap", "200", "117")  # primera ficha
            time.sleep(2)
            captura("20_adivinar_al_empezar")

    # Cartelitos de la primera partida (contra la máquina)
    guias(vistas=False)  # ya abre la app: el cartel del menú aparece en esta apertura
    time.sleep(2)
    captura("19a_guia_menu")
    adb("shell", "input", "tap", "1140", "540")  # cerrar el cartel del menú
    time.sleep(1.5)
    if tocar(id_="tarjeta1"):
        time.sleep(4)
        captura("19_guia_como_se_juega")
        adb("shell", "input", "tap", "1140", "540")  # cerrar "Así se juega"
        time.sleep(2)
        captura("19_guia_elegir")
        adb("shell", "input", "tap", "1140", "540")  # cerrar el cartel
        time.sleep(1.5)
        captura("19b_guia_cerrada")
        adb("shell", "input", "tap", "1140", "717")  # ACEPTAR
        time.sleep(5)
        captura("19c_guia_siguiente")
        # Responder a la máquina y ver los carteles del tablero rival y del contador
        adb("shell", "input", "tap", "1880", "630")  # Entendido
        time.sleep(1.5)
        adb("shell", "input", "tap", "975", "730")   # NO
        time.sleep(1.5)
        adb("shell", "input", "tap", "1337", "730")  # SÍ (una de las dos es la correcta)
        time.sleep(7)
        captura("19d_guia_tablero_rival")
        adb("shell", "input", "tap", "1200", "704")  # Entendido
        time.sleep(4)
        captura("19e_guia_contador")
    guias(vistas=True)
    reabrir()

    # Links compartidos y aviso diario
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", "caraacara://abrir?t=ZZZZ22")
    time.sleep(5)
    captura("16_link_tablero")
    tocar(texto="^(Load|Cargar|Carica)$"); time.sleep(6)
    captura("16b_link_tablero_cargar")
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", "caraacara://abrir?s=0000")
    time.sleep(7)
    captura("17_link_sala")
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "am", "broadcast", "-n", PKG + "/com.sistemasmas.quienesquien.Recordatorio\\$Receptor")
    time.sleep(3)
    adb("shell", "cmd", "statusbar", "expand-notifications")
    time.sleep(2)
    captura("18_notificacion")
    adb("shell", "cmd", "statusbar", "collapse")


try:
    main()
except Exception as e:  # la prueba nunca debe frenar la compilación
    pasos.append(f"⚠️ error en la prueba: {e}")

log = adb("logcat", "-d")
crashes = re.findall(r"FATAL EXCEPTION.*?(?=\n\S+\s+\d+\s+\d+ [VDIWEF] (?!AndroidRuntime))", log, re.S)
with open(os.path.join(OUT, "resultado.txt"), "w") as f:
    f.write("\n".join(pasos) + "\n\n")
    diag = [l for l in log.splitlines() if "CaraDiag" in l]
    if diag:
        f.write("Diagnóstico:\n" + "\n".join(diag[-30:]) + "\n\n")
    if crashes or "FATAL EXCEPTION" in log:
        f.write("💥 HUBO UN CIERRE INESPERADO:\n\n")
        ruido = ("RuntimeInit", "default boot image", "lock profiling", "Calling main entry",
                 "Shutting down VM", "VM exiting")
        lines = [l for l in log.splitlines() if "AndroidRuntime" in l and not any(r in l for r in ruido)]
        f.write("\n".join(lines[:80]))
    else:
        f.write("✅ Sin cierres inesperados\n")
print(open(os.path.join(OUT, "resultado.txt")).read())
