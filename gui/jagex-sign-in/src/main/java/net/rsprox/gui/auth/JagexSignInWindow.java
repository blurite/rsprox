package net.rsprox.gui.auth;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.browser.LocationAdapter;
import org.eclipse.swt.browser.LocationEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

public final class JagexSignInWindow {
    private String callback;

    public static void main(String[] args) throws IOException {
        String authorizationUrl;
        String state;
        try (var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            authorizationUrl = input.readLine();
            state = input.readLine();
        }
        if (authorizationUrl == null) {
            throw new IOException("Missing authorization URL");
        }
        if (state == null || state.isBlank()) {
            throw new IOException("Missing authorization state");
        }

        if (SWT.getPlatform().equals("win32")) {
            // WebView2 can start a request before the navigation cancellation takes effect.
            System.setProperty("org.eclipse.swt.browser.EdgeArgs", "--host-resolver-rules=\"MAP localhost ~NOTFOUND\"");
        }
        Display.setAppName("RSProx");
        var display = new Display();
        String callback;
        try {
            callback = new JagexSignInWindow().open(display, authorizationUrl, state);
        } finally {
            display.dispose();
        }
        if (callback == null) {
            System.exit(2);
        }
        System.out.println("callback:" + callback);
    }

    private String open(Display display, String authorizationUrl, String state) throws IOException {
        var shell = new Shell(display);
        shell.setText("Link Jagex Account");
        shell.setLayout(new GridLayout());
        var origin = new Label(shell, SWT.NONE);
        origin.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        boolean windows = SWT.getPlatform().equals("win32");
        var browser = new Browser(shell, windows ? SWT.EDGE : SWT.WEBKIT);
        if (windows && !browser.getBrowserType().equals("edge")) {
            throw new IOException("Microsoft Edge WebView2 is unavailable");
        }
        browser.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        browser.addOpenWindowListener(event -> event.required = true);
        browser.addLocationListener(new LocationAdapter() {
            @Override
            public void changing(LocationEvent event) {
                URI uri;
                try {
                    uri = URI.create(event.location);
                } catch (IllegalArgumentException ex) {
                    event.doit = false;
                    return;
                }

                if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null) {
                    if (event.top) origin.setText("https://" + uri.getRawAuthority());
                    return;
                }

                if (isInternalBrowserPage(uri)) {
                    if (event.top) origin.setText("about:" + uri.getRawSchemeSpecificPart());
                    return;
                }

                event.doit = false;
                // SWT's WebKit backends leave the top-frame flag unset in this event.
                if (callback == null && isLoopbackCallback(uri) && (event.top || (!windows && hasExpectedState(uri, state)))) {
                    callback = uri.toASCIIString();
                    display.asyncExec(() -> {
                        if (!shell.isDisposed()) shell.close();
                    });
                }
            }
        });

        shell.setSize(520, 760);
        shell.open();
        if (!browser.setUrl(authorizationUrl) && callback == null) {
            throw new IOException("Unable to open the Jagex sign-in page");
        }
        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) display.sleep();
        }
        return callback;
    }

    private static boolean isInternalBrowserPage(URI uri) {
        if (!"about".equalsIgnoreCase(uri.getScheme())) return false;
        String page = uri.getRawSchemeSpecificPart();
        // The verification widget uses these pages to initialize its frames.
        return "blank".equals(page) || "srcdoc".equals(page);
    }

    private static boolean isLoopbackCallback(URI uri) {
        return "http".equalsIgnoreCase(uri.getScheme())
            && "localhost".equalsIgnoreCase(uri.getHost())
            && uri.getUserInfo() == null
            && (uri.getPort() == -1 || uri.getPort() == 80)
            && (uri.getPath().isEmpty() || uri.getPath().equals("/"))
            && uri.getRawQuery() == null;
    }

    private static boolean hasExpectedState(URI uri, String expectedState) {
        String fragment = uri.getRawFragment();
        if (fragment == null) return false;

        String state = null;
        for (String field : fragment.split("&")) {
            int separator = field.indexOf('=');
            String name = separator == -1 ? field : field.substring(0, separator);
            if (!"state".equals(URLDecoder.decode(name, StandardCharsets.UTF_8))) continue;
            if (state != null || separator == -1) return false;
            state = URLDecoder.decode(field.substring(separator + 1), StandardCharsets.UTF_8);
        }
        return expectedState.equals(state);
    }
}
