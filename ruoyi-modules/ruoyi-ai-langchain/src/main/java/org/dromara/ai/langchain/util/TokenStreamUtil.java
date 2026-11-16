package org.dromara.ai.langchain.util;

import org.dromara.ai.langchain.domain.BaseStreamRes;
import reactor.core.publisher.Flux;

public class TokenStreamUtil {

    public static  <T extends BaseStreamRes> Flux<T> toFlux() {
        Flux<T> empty = Flux.empty();
        return empty;
    }

}
