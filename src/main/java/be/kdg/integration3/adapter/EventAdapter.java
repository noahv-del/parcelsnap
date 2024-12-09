    package be.kdg.integration3.adapter;

    import be.kdg.integration3.domain.Barcode;
    import be.kdg.integration3.presentation.BarcodeRequest;

    import java.sql.Timestamp;

    public class EventAdapter {
        public static Barcode adapt(BarcodeRequest request) {
            Barcode barcode = new Barcode();
            barcode.setBarcode(request.getBarcode());
            barcode.setCreatedAt(new Timestamp(System.currentTimeMillis()));
            return barcode;
        }
    }