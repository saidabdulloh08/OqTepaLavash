package org.example;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.*;

public class MyBotService {

    private final Map<Long, List<String>> userCarts = new HashMap<>();

    // 📱 Ask for contact
    public SendMessage requestContact(Long chatId) {
        SendMessage msg = new SendMessage(chatId.toString(), "Iltimos, raqamingizni ulashing 📱");
        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);

        KeyboardButton contactButton = new KeyboardButton("📞 Kontaktni ulashish");
        contactButton.setRequestContact(true);
        keyboard.setKeyboard(List.of(new KeyboardRow(List.of(contactButton))));

        msg.setReplyMarkup(keyboard);
        return msg;
    }

    // 👋 Intro
    public SendMessage intro(Long chatId) {
        return new SendMessage(chatId.toString(), "Salom! 😊\nBuyurtma berishga tayyormisiz?");
    }

    // 🏠 Main menu
    public SendMessage mainMenu(Long chatId) {
        SendMessage msg = new SendMessage(chatId.toString(), "Taom tanlang 🍴");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        buttons.add(List.of(createButton("🛒 Buyurtma berish", "buyurtmaID")));
        buttons.add(List.of(createButton("⚙️ Sozlamalar", "sozlamalarID")));

        markup.setKeyboard(buttons);
        msg.setReplyMarkup(markup);
        return msg;
    }

    // 🚴 Ask location
    public SendMessage askForLocation(Long chatId) {
        SendMessage msg = new SendMessage(chatId.toString(), "📍 Iltimos, joylashuvingizni yuboring");

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup();
        keyboard.setResizeKeyboard(true);

        KeyboardButton locBtn = new KeyboardButton("📍 Joylashuvni yuborish");
        locBtn.setRequestLocation(true);
        KeyboardButton cartBtn = new KeyboardButton("🛒 Savatcha");

        keyboard.setKeyboard(List.of(new KeyboardRow(List.of(locBtn, cartBtn))));
        msg.setReplyMarkup(keyboard);
        return msg;
    }

    // 🍱 Category list
    public SendMessage showCategories(Long chatId) {
        SendMessage msg = new SendMessage(chatId.toString(), "Kategoriya tanlang 🍽");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        rows.add(List.of(createButton("🍔 Fast Food", "cat_fastfood"), createButton("🍣 Asian", "cat_asian")));
        rows.add(List.of(createButton("🍰 Dessert", "cat_dessert"), createButton("☕ Drinks", "cat_drinks")));
        rows.add(List.of(createButton("🛒 Savatchani ko‘rish", "cart_show")));

        markup.setKeyboard(rows);
        msg.setReplyMarkup(markup);
        return msg;
    }

    // 🍔 Items by category
    public SendMessage showItemsByCategory(Long chatId, String category) {
        String text = switch (category) {
            case "cat_fastfood" -> "🍔 Fast Food menyusi:";
            case "cat_asian" -> "🍣 Asian taomlar:";
            case "cat_dessert" -> "🍰 Shirinliklar:";
            case "cat_drinks" -> "☕ Ichimliklar:";
            default -> "Kategoriya topilmadi";
        };

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        switch (category) {
            case "cat_fastfood" -> {
                rows.add(List.of(createButton("🍕 Pizza", "food_pizza")));
                rows.add(List.of(createButton("🍔 Burger", "food_burger")));
                rows.add(List.of(createButton("🍟 Fries", "food_fries")));
            }
            case "cat_asian" -> {
                rows.add(List.of(createButton("🍣 Sushi", "food_sushi")));
                rows.add(List.of(createButton("🍜 Ramen", "food_ramen")));
                rows.add(List.of(createButton("🥟 Dumplings", "food_dumplings")));
            }
            case "cat_dessert" -> {
                rows.add(List.of(createButton("🍰 Cake", "food_cake")));
                rows.add(List.of(createButton("🧁 Cupcake", "food_cupcake")));
                rows.add(List.of(createButton("🍦 Ice Cream", "food_icecream")));
            }
            case "cat_drinks" -> {
                rows.add(List.of(createButton("☕ Coffee", "food_coffee")));
                rows.add(List.of(createButton("🥤 Cola", "food_cola")));
                rows.add(List.of(createButton("🧃 Juice", "food_juice")));
                rows.add(List.of(createButton("💧 Water", "food_water")));
            }
        }

        rows.add(List.of(createButton("⬅️ Ortga", "buyurtmaID")));
        markup.setKeyboard(rows);

        SendMessage msg = new SendMessage(chatId.toString(), text + "\nTaomni tanlang:");
        msg.setReplyMarkup(markup);
        return msg;
    }

    // ➕ Add to cart
    public SendMessage addToCart(Long chatId, String data) {
        String food = data.replace("food_", "");
        String foodName = switch (food) {
            case "pizza" -> "🍕 Pizza";
            case "burger" -> "🍔 Burger";
            case "fries" -> "🍟 Fries";
            case "sushi" -> "🍣 Sushi";
            case "ramen" -> "🍜 Ramen";
            case "dumplings" -> "🥟 Dumplings";
            case "cake" -> "🍰 Cake";
            case "cupcake" -> "🧁 Cupcake";
            case "icecream" -> "🍦 Ice Cream";
            case "coffee" -> "☕ Coffee";
            case "cola" -> "🥤 Cola";
            case "juice" -> "🧃 Juice";
            case "water" -> "💧 Water";
            default -> "Noma’lum taom";
        };

        userCarts.computeIfAbsent(chatId, k -> new ArrayList<>()).add(foodName);

        return new SendMessage(chatId.toString(),
                foodName + " savatchaga qo‘shildi 🛒\nSavatchani ko‘rish uchun pastdagi tugmani bosing:");
    }

    // 🛒 Show cart
    public SendMessage showCart(Long chatId) {
        List<String> cart = userCarts.getOrDefault(chatId, new ArrayList<>());

        StringBuilder text = new StringBuilder("🛒 Sizning savatchangiz:\n");
        if (cart.isEmpty()) {
            text.append("Savatcha bo‘sh 😕");
        } else {
            for (int i = 0; i < cart.size(); i++) {
                text.append(i + 1).append(". ").append(cart.get(i)).append("\n");
            }
        }

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(List.of(createButton("✅ Tasdiqlash", "cart_confirm")));
        rows.add(List.of(createButton("🗑 Tozalash", "cart_clear")));
        markup.setKeyboard(rows);

        SendMessage msg = new SendMessage(chatId.toString(), text.toString());
        msg.setReplyMarkup(markup);
        return msg;
    }

    // 🧹 Clear cart
    public SendMessage clearCart(Long chatId) {
        userCarts.remove(chatId);
        return new SendMessage(chatId.toString(), "🗑 Savatcha tozalandi.");
    }

    // ✅ Confirm order
    public SendMessage confirmOrder(Long chatId) {
        userCarts.remove(chatId);
        return new SendMessage(chatId.toString(), "✅ Buyurtma qabul qilindi!\nTez orada operator siz bilan bog‘lanadi.");
    }

    // ⚙️ Settings
    public SendMessage settings(Long chatId) {
        return new SendMessage(chatId.toString(), "⚙️ Sozlamalar mavjud emas.");
    }

    // ❓ Unknown command
    public SendMessage unknownCommand(Long chatId) {
        return new SendMessage(chatId.toString(), "Kechirasiz, bu buyruqni tushunmadim 😅");
    }

    // 🔘 Helper
    private InlineKeyboardButton createButton(String text, String callbackData) {
        InlineKeyboardButton btn = new InlineKeyboardButton();
        btn.setText(text);
        btn.setCallbackData(callbackData);
        return btn;
    }
}
