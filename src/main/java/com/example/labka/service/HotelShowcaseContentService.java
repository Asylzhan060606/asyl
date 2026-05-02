package com.example.labka.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HotelShowcaseContentService {

    private final Map<String, HotelShowcaseContent> contentByHotel = buildContent();

    public HotelShowcaseContent getFor(String hotelName, String fallbackImageUrl) {
        HotelShowcaseContent content = contentByHotel.get(hotelName);
        if (content != null) {
            return content;
        }
        return new HotelShowcaseContent(
                "Бұл қонақүй ыңғайлы орналасуымен, тыныш атмосферасымен және брондауға ыңғайлы сервисімен ерекшеленеді.",
                "Іскерлік сапарға да, демалысқа да қолайлы заманауи кеңістік.",
                List.of("Қолайлы локация", "Таза әрі жайлы бөлмелер", "Жылдам брондау процесі"),
                List.of(fallbackImageUrl, fallbackImageUrl, fallbackImageUrl)
        );
    }

    private Map<String, HotelShowcaseContent> buildContent() {
        Map<String, HotelShowcaseContent> map = new LinkedHashMap<>();

        map.put("The Ritz Paris", new HotelShowcaseContent(
                "The Ritz Paris — классикалық француз сәні мен жоғары деңгейлі сервисті біріктіретін әйгілі люкс отель. Париждің орталығында орналасқан бұл қонақүй романтикалық сапар мен премиум демалыс үшін өте қолайлы.",
                "Салтанатты интерьер, тарихи атмосфера және тыныш premium ambience.",
                List.of("Place Vendome маңында орналасқан", "Классикалық люкс стиль", "Жоғары деңгейлі сервис"),
                List.of(
                        "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1455587734955-081b22074882?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1522798514-97ceb8c4f1c8?auto=format&fit=crop&w=1400&q=80"
                )
        ));

        map.put("Four Seasons Istanbul", new HotelShowcaseContent(
                "Four Seasons Istanbul тарихи ауданның ішінде орналасқан және қала мәдениетін заманауи жайлылықпен ұштастырады. Туристік орындарға жақын болғысы келетін қонақтар үшін өте ыңғайлы таңдау.",
                "Тарихи архитектура мен бутик форматтағы тыныш сервис.",
                List.of("Sultanahmet аймағында", "Тарихи ғимарат", "Жаяу серуенге ыңғайлы орын"),
                List.of(
                        "https://images.unsplash.com/photo-1524231757912-21f4fe3a7200?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1541432901042-2d8bd64b4a9b?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1400&q=80"
                )
        ));

        map.put("Marina Bay Sands", new HotelShowcaseContent(
                "Marina Bay Sands — Сингапурдың ең танымал символдарының бірі. Панорамалық көрініс, ерекше архитектура және ірі entertainment аймағы оны демалыс үшін де, премиум experience үшін де тартымды етеді.",
                "Заманауи мегаполис vibe, skyline көрінісі және lively атмосфера.",
                List.of("Iconic skyline view", "Танымал rooftop experience", "Қаланың орталығында"),
                List.of(
                        "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c7/Marina_Bay_Sands_%28I%29.jpg/3840px-Marina_Bay_Sands_%28I%29.jpg",
                        "https://images.unsplash.com/photo-1496939376851-89342e90adcd?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1400&q=80"
                )
        ));

        map.put("Burj Al Arab", new HotelShowcaseContent(
                "Burj Al Arab — Дубайдағы luxury hospitality символы. Ерекше силуэті мен жоғары деңгейлі сервисі бұл отельді эксклюзивті демалыс іздейтін қонақтар үшін ерекше нұсқаға айналдырады.",
                "Luxury деңгейі жоғары, әсерлі интерьер және iconic Dubai feel.",
                List.of("Дубайдың символдық отелі", "Premium luxury experience", "Жоғары деңгейлі сервис"),
                List.of(
                        "https://upload.wikimedia.org/wikipedia/en/2/2a/Burj_Al_Arab%2C_Dubai%2C_by_Joi_Ito_Dec2007.jpg",
                        "https://images.unsplash.com/photo-1518684079-3c830dcef090?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1504215680853-026ed2a45def?auto=format&fit=crop&w=1400&q=80"
                )
        ));

        map.put("The Plaza", new HotelShowcaseContent(
                "The Plaza — Нью-Йорктегі классикалық luxury қонақүйлердің бірі. Central Park маңындағы локациясы мен тарихи беделі оны қаладағы беделді демалыс үшін қолайлы етеді.",
                "Классикалық New York luxury және urban elegance.",
                List.of("Central Park қасында", "Тарихи бедел", "Қалалық luxury experience"),
                List.of(
                        "https://images.unsplash.com/photo-1445019980597-93fa8acb246c?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=1400&q=80",
                        "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?auto=format&fit=crop&w=1400&q=80"
                )
        ));

        return map;
    }
}
