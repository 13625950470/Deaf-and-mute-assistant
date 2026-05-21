// // OLED.cpp
// #include "OLED.h"
// #include <U8g2lib.h>
// #include <stdarg.h>

// U8G2_SSD1306_128X64_NONAME_F_SW_I2C u8g2(U8G2_R0,OLED_SCL,OLED_SDA,U8X8_PIN_NONE);

// void oled_init() {
//   u8g2.begin();
//   u8g2.enableUTF8Print(); 
//   u8g2.setPowerSave(0);
// }

// void oled_clear() {
//   u8g2.clearBuffer();
// }

// void oled_update() {
//   u8g2.sendBuffer();
// }

// void oled_set_font(const uint8_t* font) {
//   if (font) {
//     u8g2.setFont(font);
//   }
// }

// void oled_set_cursor(int x, int y) {
//   u8g2.setCursor(x, y);
// }

// void oled_print(const char* text, int x, int y) {
//   if (x != -1 && y != -1) {
//     u8g2.setCursor(x, y);
//   }
//   u8g2.print(text);
// }

// void oled_draw_utf8(int x, int y, const char* text) {
//   u8g2.drawUTF8(x, y, text); 
// }

// void oled_printf_utf8(int x, int y, const char* format, ...) {
//   char buf[64];
//   va_list args;
//   va_start(args, format);
//   vsnprintf(buf, sizeof(buf), format, args);
//   va_end(args);
//   u8g2.drawUTF8(x, y, buf);
// }