package com.tripinaja.config;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

@Component
public class NavigationScrollConfig
        implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {

        event.getSource().addUIInitListener(uiEvent -> {

            uiEvent.getUI().addAfterNavigationListener(
                navigationEvent -> {

                    uiEvent.getUI().getPage().executeJs(
                        "requestAnimationFrame(() => {" +
                        "  window.scrollTo(0, 0);" +
                        "  document.documentElement.scrollTop = 0;" +
                        "  if (document.body) {" +
                        "    document.body.scrollTop = 0;" +
                        "  }" +
                        "});"
                    );

                }
            );

        });

    }
}