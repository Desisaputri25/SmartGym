package smartgym.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class TipeMember {

    public static final String REGULER = "Reguler";
    public static final String VIP = "VIP";
    public static final String PELAJAR = "Pelajar";

    public static final List<String> DAFTAR =
            Collections.unmodifiableList(Arrays.asList(REGULER, VIP, PELAJAR));

    private TipeMember() {
    }
}
