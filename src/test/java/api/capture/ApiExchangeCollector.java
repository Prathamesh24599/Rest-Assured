package api.capture;

import java.util.ArrayList;
import java.util.List;

public final class ApiExchangeCollector {

    private static final ThreadLocal<List<ApiExchange>> EXCHANGES =
            ThreadLocal.withInitial(ArrayList::new);

    private ApiExchangeCollector() {
    }

    public static void record(ApiExchange exchange) {
        if (exchange != null) {
            EXCHANGES.get().add(exchange);
        }
    }

    public static List<ApiExchange> getCurrentTestExchanges() {
        return new ArrayList<>(EXCHANGES.get());
    }

    public static void clear() {
        EXCHANGES.remove();
    }
}
