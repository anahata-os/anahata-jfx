package com.anahata.jfx.currency;

import com.anahata.jfx.currency.CurrencyListViewCellFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;

/**
 * Utility class to work with currencies in jobtracking UI.
 *
 * @author Pablo Rodriguez Pina <pablo@anahata-it.com.au>
 */
public final class CurrencyUtils {
    /**
     * Turns a combo box into a currency combo by setting the items list, cell factory and button cell factory.
     *
     * @param combo the combo
     */
    public static void prepareCombo(ComboBox combo) {
        combo.setPrefWidth(65);
        combo.setMinWidth(Control.USE_PREF_SIZE);
        combo.setMaxWidth(Control.USE_PREF_SIZE);
        combo.getItems().setAll(SORTED_CURRENCIES);
        combo.setButtonCell(CurrencyListViewCellFactory.MEDIUM_INSTANCE.call(null));
        combo.setCellFactory(CurrencyListViewCellFactory.LONG_INSTANCE);
    }

    /**
     * Currencies sorted alphabetically with AUD, EUR and CHF on top.
     */
    public static final List<Currency> SORTED_CURRENCIES;
    static {
        List<Currency> all = new ArrayList(Currency.getAvailableCurrencies());
        Collections.sort(all, new CurrencyComparator());
        Currency aud = Currency.getInstance("AUD");
        Currency nzd = Currency.getInstance("NZD");
        Currency eur = Currency.getInstance("EUR");
        Currency chf = Currency.getInstance("CHF");
        List<Currency> top = new ArrayList();
        top.add(aud);
        top.add(nzd);
        top.add(eur);
        top.add(chf);
        all.removeAll(top);
        all.addAll(0, top);
        SORTED_CURRENCIES = Collections.unmodifiableList(all);
    }

    /**
     * Compares currencies alphabetically,
     */
    private static class CurrencyComparator implements Comparator<Currency> {
        @Override
        public int compare(Currency o1, Currency o2) {
            return o1.getCurrencyCode().compareTo(o2.getCurrencyCode());
        }
    }
}

