package basisdata;

/** Dibungkus dari SQLException agar lapisan atas tidak perlu mengenal JDBC. */
public class GalatData extends RuntimeException {

    public GalatData(String pesan, Throwable sebab) {
        super(pesan + (sebab != null && sebab.getMessage() != null ? ": " + sebab.getMessage() : ""), sebab);
    }
}
