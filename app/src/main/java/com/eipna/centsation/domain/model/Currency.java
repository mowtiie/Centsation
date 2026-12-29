package com.eipna.centsation.domain.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum Currency {
    AFGHANI("Afghan Afghani", "AFN", "؋"),
    LEK("Albanian Lek", "ALL", "L"),
    ALGERIAN_DINAR("Algerian Dinar", "DZD", "د.ج"),
    ARGENTINE_PESO("Argentine Peso", "ARS", "$"),
    ARMENIAN_DRAM("Armenian Dram", "AMD", "֏"),
    AUSTRALIAN_DOLLAR("Australian Dollar", "AUD", "$"),
    AZERBAIJANI_MANAT("Azerbaijani Manat", "AZN", "₼"),
    BAHAMIAN_DOLLAR("Bahamian Dollar", "BSD", "$"),
    BAHRAINI_DINAR("Bahraini Dinar", "BHD", ".د.ب"),
    BANGLADESHI_TAKA("Bangladeshi Taka", "BDT", "৳"),
    BARBADOS_DOLLAR("Barbadian Dollar", "BBD", "$"),
    BELARUSIAN_RUBLE("Belarusian Ruble", "BYN", "Br"),
    BELIZE_DOLLAR("Belize Dollar", "BZD", "$"),
    BERMUDIAN_DOLLAR("Bermudian Dollar", "BMD", "$"),
    BHUTANESE_NGULTRUM("Bhutanese Ngultrum", "BTN", "Nu."),
    BOLIVIAN_BOLIVIANO("Bolivian Boliviano", "BOB", "Bs."),
    BOSNIAN_CONVERTIBLE_MARK("Bosnian Convertible Mark", "BAM", "KM"),
    BOTSWANA_PULA("Botswana Pula", "BWP", "P"),
    BRAZILIAN_REAL("Brazilian Real", "BRL", "R$"),
    BRITISH_POUND("British Pound Sterling", "GBP", "£"),
    BRUNEI_DOLLAR("Brunei Dollar", "BND", "$"),
    BULGARIAN_LEV("Bulgarian Lev", "BGN", "лв."),
    BURUNDIAN_FRANC("Burundian Franc", "BIF", "Fr"),
    CAMBODIAN_RIEL("Cambodian Riel", "KHR", "៛"),
    CANADIAN_DOLLAR("Canadian Dollar", "CAD", "$"),
    CAPE_VERDEAN_ESCUDO("Cape Verdean Escudo", "CVE", "$"),
    CENTRAL_AFRICAN_CFA_FRANC("Central African CFA Franc", "XAF", "FCFA"),
    CHILEAN_PESO("Chilean Peso", "CLP", "$"),
    CHINESE_YUAN("Chinese Yuan", "CNY", "¥"),
    COLOMBIAN_PESO("Colombian Peso", "COP", "$"),
    COMORO_FRANC("Comorian Franc", "KMF", "CF"),
    CONGOLESE_FRANC("Congolese Franc", "CDF", "FC"),
    COSTA_RICAN_COLON("Costa Rican Colón", "CRC", "₡"),
    CROATIAN_KUNA("Croatian Kuna", "HRK", "kn"),
    CUBAN_PESO("Cuban Peso", "CUP", "$"),
    CZECH_KORUNA("Czech Koruna", "CZK", "Kč"),
    DANISH_KRONE("Danish Krone", "DKK", "kr"),
    DJIBOUTI_FRANC("Djiboutian Franc", "DJF", "Fdj"),
    DOMINICAN_PESO("Dominican Peso", "DOP", "$"),
    EAST_CARIBBEAN_DOLLAR("East Caribbean Dollar", "XCD", "$"),
    EGYPTIAN_POUND("Egyptian Pound", "EGP", "ج.م"),
    EL_SALVADOR_COLON("El Salvador Colón", "SVC", "$"),
    ERITREAN_NAKFA("Eritrean Nakfa", "ERN", "Nfk"),
    ESTONIAN_KROON("Estonian Kroon", "EEK", "kr"),
    ETHIOPIAN_BIRR("Ethiopian Birr", "ETB", "Br"),
    EURO("Euro", "EUR", "€"),
    FRANC("Fijian Dollar", "FJD", "$"),
    GAMBIA_DALASI("Gambian Dalasi", "GMD", "D"),
    GEORGIAN_LARI("Georgian Lari", "GEL", "₾"),
    GHANAIAN_CEDI("Ghanaian Cedi", "GHS", "₵"),
    GIBRALTAR_POUND("Gibraltar Pound", "GIP", "£"),
    GUATEMALAN_QUETZAL("Guatemalan Quetzal", "GTQ", "Q"),
    GUINEAN_FRANC("Guinean Franc", "GNF", "FG"),
    GUYANESE_DOLLAR("Guyanese Dollar", "GYD", "$"),
    HAITIAN_GOURDE("Haitian Gourde", "HTG", "G"),
    HONDURAN_LEMPIRA("Honduran Lempira", "HNL", "L"),
    HUNGARIAN_FORINT("Hungarian Forint", "HUF", "Ft"),
    ICELANDIC_KRONA("Icelandic Króna", "ISK", "kr"),
    INDIAN_RUPEE("Indian Rupee", "INR", "₹"),
    INDONESIAN_RUPIAH("Indonesian Rupiah", "IDR", "Rp"),
    IRANIAN_RIAL("Iranian Rial", "IRR", "﷼"),
    IRAQI_DINAR("Iraqi Dinar", "IQD", "ع.د"),
    ISRAELI_NEW_SHEKEL("Israeli New Shekel", "ILS", "₪"),
    JAMAICAN_DOLLAR("Jamaican Dollar", "JMD", "$"),
    JAPANESE_YEN("Japanese Yen", "JPY", "¥"),
    JORDANIAN_DINAR("Jordanian Dinar", "JOD", "د.أ"),
    KAZAKHSTANI_TENGE("Kazakhstani Tenge", "KZT", "₸"),
    KENYAN_SHILLING("Kenyan Shilling", "KES", "KSh"),
    KOREAN_WON("South Korean Won", "KRW", "₩"),
    KUWAITI_DINAR("Kuwaiti Dinar", "KWD", "د.ك"),
    KYRGYZSTANI_SOM("Kyrgyzstani Som", "KGS", "с"),
    LAO_KIP("Lao Kip", "LAK", "₭"),
    LATVIAN_LATS("Latvian Lats", "LVL", "Ls"),
    LEBANESE_POUND("Lebanese Pound", "LBP", "ل.ل"),
    LESOTHO_LOTI("Lesotho Loti", "LSL", "M"),
    LIBERIAN_DOLLAR("Liberian Dollar", "LRD", "$"),
    LIBYAN_DINAR("Libyan Dinar", "LYD", "ل.د"),
    LITHUANIAN_LITAS("Lithuanian Litas", "LTL", "Lt"),
    MACANESE_PATACA("Macanese Pataca", "MOP", "P"),
    MALAGASY_ARIARY("Malagasy Ariary", "MGA", "Ar"),
    MALAWIAN_KWACHA("Malawian Kwacha", "MWK", "K"),
    MALAYSIAN_RINGGIT("Malaysian Ringgit", "MYR", "RM"),
    MALDIVIAN_RUFIYAA("Maldivian Rufiyaa", "MVR", "Rf"),
    MAURITANIAN_OUGUIYA("Mauritanian Ouguiya", "MRU", "UM"),
    MAURITIUS_RUPEE("Mauritian Rupee", "MUR", "₨"),
    MEXICAN_PESO("Mexican Peso", "MXN", "$"),
    MOLDOVAN_LEU("Moldovan Leu", "MDL", "L"),
    MONGOLIAN_TUGRIK("Mongolian Tögrög", "MNT", "₮"),
    MOROCCAN_DIRHAM("Moroccan Dirham", " MAD", "د.م."),
    MOZAMBICAN_METICAL("Mozambican Metical", "MZN", "MT"),
    MYANMAR_KYAT("Myanmar Kyat", "MMK", "K"),
    NAMIBIAN_DOLLAR("Namibian Dollar", "NAD", "$"),
    NEPALESE_RUPEE("Nepalese Rupee", "NPR", "Rs"),
    NETHERLANDS_ANTILLEAN_GUILDER("Netherlands Antillean Guilder", "ANG", "ƒ"),
    NEW_ZEALAND_DOLLAR("New Zealand Dollar", "NZD", "$"),
    NICARAGUAN_CORDOBA("Nicaraguan Córdoba", "NIO", "C$"),
    NIGERIAN_NAIRA("Nigerian Naira", "NGN", "₦"),
    NORTH_KOREAN_WON("North Korean Won", "KPW", "₩"),
    NORWEGIAN_KRONE("Norwegian Krone", "NOK", "kr"),
    OMANI_RIAL("Omani Rial", "OMR", "ر.ع."),
    PAKISTANI_RUPEE("Pakistani Rupee", "PKR", "Rs"),
    PANAMANIAN_BALBOA("Panamanian Balboa", "PAB", "B/."),
    PARAGUAYAN_GUARANI("Paraguayan Guarani", "PYG", "₲"),
    PERUVIAN_NUEVO_SOL("Peruvian Nuevo Sol", "PEN", "S/"),
    PHILIPPINE_PESO("Philippine Peso", "PHP", "₱"),
    POLISH_ZLOTY("Polish Zloty", "PLN", "zł"),
    QATARI_RIAL("Qatari Rial", "QAR", "ر.ق"),
    ROMANIAN_LEU("Romanian Leu", "RON", "lei"),
    RUSSIAN_RUBLE("Russian Ruble", "RUB", "₽"),
    RWANDAN_FRANC("Rwandan Franc", "RWF", "FRw"),
    SAINT_HELENA_POUND("Saint Helena Pound", "SHP", "£"),
    SAMOAN_TALA("Samoan Tala", "WST", "T"),
    SAUDI_RIAL("Saudi Riyal", "SAR", "ر.س"),
    SERBIAN_DINAR("Serbian Dinar", "RSD", "дин."),
    SINGAPORE_DOLLAR("Singapore Dollar", "SGD", "$"),
    SLOVAK_KORUNA("Slovak Koruna", "SKK", "Sk"),
    SLOVENIAN_TOLAR("Slovenian Tolar", "SIT", "SIT"),
    SOLOMON_ISLANDS_DOLLAR("Solomon Islands Dollar", "SBD", "$"),
    SOMALI_SHILLING("Somali Shilling", "SOS", "S"),
    SOUTH_AFRICAN_RAND("South African Rand", "ZAR", "R"),
    SOUTH_SUDANESE_POUND("South Sudanese Pound", "SSP", "£"),
    SRI_LANKAN_RUPEE("Sri Lankan Rupee", "LKR", "Rs"),
    SUDANESE_POUND("Sudanese Pound", "SDG", "ج.س."),
    SWEDISH_KRONA("Swedish Krona", "SEK", "kr"),
    SWISS_FRANC("Swiss Franc", "CHF", "CHF"),
    SYRIAN_POUND("Syrian Pound", "SYP", "ل.س"),
    TAIWANESE_DOLLAR("New Taiwan Dollar", "TWD", "NT$"),
    TANZANIAN_SHILLING("Tanzanian Shilling", "TZS", "TSh"),
    THAI_BAHT("Thai Baht", "THB", "฿"),
    TONGAN_PAANGA("Tongan Paʻanga", "TOP", "T$"),
    TRINIDAD_AND_TOBAGO_DOLLAR("Trinidad and Tobago Dollar", "TTD", "$"),
    TUNISIAN_DINAR("Tunisian Dinar", "TND", "د.ت"),
    TURKISH_LIRA("Turkish Lira", "TRY", "₺"),
    TURKMENISTANI_MANAT("Turkmenistani Manat", "TMT", "m"),
    UGANDA_SHILLING("Ugandan Shilling", "UGX", "USh"),
    UKRAINIAN_HRYVNIA("Ukrainian Hryvnia", "UAH", "₴"),
    UNITED_ARAB_EMIRATES_DIRHAM("United Arab Emirates Dirham", "AED", "د.إ"),
    UNITED_STATES_DOLLAR("United States Dollar", "USD", "$"),
    URUGUAYAN_PESO("Uruguayan Peso", "UYU", "$"),
    UZBEKISTANI_SOM("Uzbekistani Som", "UZS", "лв."),
    VENEZUELAN_BOLIVAR("Venezuelan Bolívar", "VES", "Bs.S."),
    VIETNAMESE_DONG("Vietnamese Dong", "VND", "₫"),
    WEST_AFRICAN_CFA_FRANC("West African CFA Franc", "XOF", "CFA"),
    ZAMBIAN_KWACHA("Zambian Kwacha", "ZMW", "K"),
    ZIMBABWEAN_DOLLAR("Zimbabwean Dollar", "ZWL", "$");

    public static final Currency[] currencies;
    public final String NAME;
    public final String CODE;
    public final String SYMBOL;

    static {
        currencies = values();
    }

    Currency(String name, String code, String symbol) {
        this.NAME = name;
        this.CODE = code;
        this.SYMBOL = symbol;
    }

    private static final Map<String, Currency> BY_CODE = new HashMap<>();
    private static final Set<String> RTL_CODES = new HashSet<>(Arrays.asList(
            "ILS", "SAR", "AED", "EGP", "IRR", "IQD", "JOD",
            "KWD", "LBP", "OMR", "QAR", "SYP", "YER", "PKR"));

    static {
        for (Currency currency : currencies) BY_CODE.putIfAbsent(currency.CODE, currency);
    }

    /** Currencies that are customarily written after the amount, as in "1 €". */
    private static final Set<String> SUFFIX_CODES = new HashSet<>(Arrays.asList(
            "AMD", "BAM", "BGN", "BYN", "CHF", "CZK", "DKK", "EEK", "EUR", "GEL", "HRK", "HUF",
            "ISK", "KGS", "KZT", "LTL", "LVL", "NOK", "PLN", "RON", "RSD", "RUB", "SEK", "SIT",
            "SKK", "UAH", "VND"));

    public static boolean isSymbolAfterAmount(String code) {
        return SUFFIX_CODES.contains(code);
    }

    /** True if the code belongs to a currency the app offers. */
    public static boolean isKnownCode(String code) {
        return BY_CODE.containsKey(code);
    }

    public static boolean isRTLCurrency(String code) {
        return RTL_CODES.contains(code);
    }

    /** The currency with this code, or the Philippine peso for null or unrecognised input. */
    public static Currency fromCode(String code) {
        Currency found = BY_CODE.get(code);
        return found != null ? found : PHILIPPINE_PESO;
    }

    public static String getName(String code) {
        Currency found = BY_CODE.get(code);
        return found == null ? null : found.NAME;
    }

    public static String getSymbol(String code) {
        Currency found = BY_CODE.get(code);
        return found == null ? null : found.SYMBOL;
    }

    public static String[] getNames() {
        String[] names = new String[values().length];
        for (int i = 0; i < values().length; i++) {
            names[i] = String.format("%s (%s)", values()[i].NAME, values()[i].SYMBOL);
        }
        return names;
    }

    public static String[] getCodes() {
        String[] codes = new String[values().length];
        for (int i = 0; i < values().length; i++) {
            codes[i] = values()[i].CODE;
        }
        return codes;
    }
}