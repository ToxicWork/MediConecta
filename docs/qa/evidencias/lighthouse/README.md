# Lighthouse: puntaje de accesibilidad (27/11/2026)

Lighthouse 13.5.0, categoría Accesibilidad, con la sesión de cada rol, a 360, 768 y 1280 px. Mínimo pedido: 90.
Corrida local contra la rama `entrega-final` (WildFly 41 y PostgreSQL 16 recién levantados):

```
set LIGHTHOUSE=npx.cmd --yes lighthouse@13.5.0
python pruebas/prueba_accesibilidad.py
```

Resultado: **27 de 27 combinaciones con 90 o más (de 92 a 98)**. Los reportes completos a 1280 px están en esta carpeta.

Resumen para entregar: `Evidencia_Lighthouse_Grupo4_MediConecta.pdf` (la tabla y la captura de cada reporte).

En las dos pantallas de Pagos, Lighthouse avisa que la página no terminó de cargar dentro de su tiempo límite: esa
pantalla se actualiza sola cada 5 s (`p:poll`) y la red nunca queda quieta. Las auditorías de accesibilidad corrieron
todas sobre la página ya cargada (ninguna quedó sin resultado), y axe tampoco encontró violaciones críticas ahí.

| Rol | Pantalla | Ancho | Puntaje | Lo que descuenta |
| --- | --- | --- | --- | --- |
| administrativo | pagos | 360 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| administrativo | pagos | 768 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| administrativo | pagos | 1280 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| administrativo | usuarios | 360 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| administrativo | usuarios | 768 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| administrativo | usuarios | 1280 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | agenda | 360 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | agenda | 768 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | agenda | 1280 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | historia | 360 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | historia | 768 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | historia | 1280 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | pagos | 360 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | pagos | 768 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| paciente | pagos | 1280 px | 92 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | agenda | 360 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | agenda | 768 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | agenda | 1280 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | historia | 360 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | historia | 768 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| profesional | historia | 1280 px | 93 | Background and foreground colors do not have a sufficient contrast ratio.; Heading elements are not in a sequentially-descending order; Document does not have a main landmark. |
| sin sesión | login | 360 px | 98 | Document does not have a main landmark. |
| sin sesión | login | 768 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Document does not have a main landmark. |
| sin sesión | login | 1280 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Document does not have a main landmark. |
| sin sesión | registro | 360 px | 98 | Document does not have a main landmark. |
| sin sesión | registro | 768 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Document does not have a main landmark. |
| sin sesión | registro | 1280 px | 94 | Background and foreground colors do not have a sufficient contrast ratio.; Document does not have a main landmark. |
