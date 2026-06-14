package com.emv.qrcode;

import com.emv.qrcode.core.model.cpm.BERTLV;
import com.emv.qrcode.core.model.cpm.BERTag;
import com.emv.qrcode.decoder.cpm.DecoderCpm;
import com.emv.qrcode.decoder.mpm.DecoderMpm;
import com.emv.qrcode.model.cpm.ConsumerPresentedMode;
import com.emv.qrcode.model.mpm.MerchantPresentedMode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

public class QrCodeDecoderCli {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .registerTypeHierarchyAdapter(BERTag.class, new BERTagSerializer())
            .registerTypeHierarchyAdapter(BERTLV.class, new BERTLVSerializer())
            .create();

    public static void main(String[] args) {
        try {
            CliOptions options = parseArgs(args);
            Object result = decode(options);
            System.out.println(GSON.toJson(result));
        } catch (CliArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Decode error: " + e.getMessage());
            System.exit(2);
        }
    }

    static Object decode(CliOptions options) throws Exception {
        if ("mpm".equalsIgnoreCase(options.mode)) {
            return DecoderMpm.decode(options.data, MerchantPresentedMode.class);
        } else {
            return DecoderCpm.decode(options.data, ConsumerPresentedMode.class);
        }
    }

    static CliOptions parseArgs(String[] args) throws CliArgumentException {
        String mode = null;
        String data = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--mode":
                    if (i + 1 >= args.length) {
                        throw new CliArgumentException("Error: --mode requires a value (mpm or cpm)");
                    }
                    mode = args[++i];
                    break;
                case "--data":
                    if (i + 1 >= args.length) {
                        throw new CliArgumentException("Error: --data requires a value");
                    }
                    data = args[++i];
                    break;
                default:
                    throw new CliArgumentException("Error: Unknown argument '" + args[i] + "'");
            }
        }

        if (mode == null) {
            throw new CliArgumentException("Error: --mode is required (mpm or cpm)");
        }
        if (!"mpm".equalsIgnoreCase(mode) && !"cpm".equalsIgnoreCase(mode)) {
            throw new CliArgumentException("Error: --mode must be 'mpm' or 'cpm', got '" + mode + "'");
        }
        if (data == null || data.isEmpty()) {
            throw new CliArgumentException("Error: --data is required and cannot be empty");
        }

        return new CliOptions(mode.toLowerCase(), data);
    }

    static class CliOptions {
        final String mode;
        final String data;

        CliOptions(String mode, String data) {
            this.mode = mode;
            this.data = data;
        }
    }

    static class CliArgumentException extends Exception {
        CliArgumentException(String message) {
            super(message);
        }
    }

    private static class BERTagSerializer implements JsonSerializer<BERTag> {
        @Override
        public JsonElement serialize(BERTag src, Type typeOfSrc, JsonSerializationContext context) {
            return context.serialize(src.toString());
        }
    }

    private static class BERTLVSerializer implements JsonSerializer<BERTLV> {
        @Override
        public JsonElement serialize(BERTLV src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.add("tag", context.serialize(src.getTag()));
            obj.addProperty("value", src.getStringValue());
            return obj;
        }
    }
}
