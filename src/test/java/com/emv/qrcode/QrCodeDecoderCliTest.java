package com.emv.qrcode;

import com.emv.qrcode.model.cpm.ConsumerPresentedMode;
import com.emv.qrcode.model.mpm.MerchantPresentedMode;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class QrCodeDecoderCliTest {

    @Test
    void testParseArgsMpm() throws Exception {
        QrCodeDecoderCli.CliOptions opts = QrCodeDecoderCli.parseArgs(new String[]{"--mode", "mpm", "--data", "000201"});
        assertThat(opts.mode, is("mpm"));
        assertThat(opts.data, is("000201"));
    }

    @Test
    void testParseArgsCpm() throws Exception {
        QrCodeDecoderCli.CliOptions opts = QrCodeDecoderCli.parseArgs(new String[]{"--mode", "CPM", "--data", "abc"});
        assertThat(opts.mode, is("cpm"));
        assertThat(opts.data, is("abc"));
    }

    @Test
    void testParseArgsMissingMode() {
        assertThrows(QrCodeDecoderCli.CliArgumentException.class,
                () -> QrCodeDecoderCli.parseArgs(new String[]{"--data", "000201"}));
    }

    @Test
    void testParseArgsMissingData() {
        assertThrows(QrCodeDecoderCli.CliArgumentException.class,
                () -> QrCodeDecoderCli.parseArgs(new String[]{"--mode", "mpm"}));
    }

    @Test
    void testParseArgsInvalidMode() {
        assertThrows(QrCodeDecoderCli.CliArgumentException.class,
                () -> QrCodeDecoderCli.parseArgs(new String[]{"--mode", "invalid", "--data", "000201"}));
    }

    @Test
    void testParseArgsUnknownArg() {
        assertThrows(QrCodeDecoderCli.CliArgumentException.class,
                () -> QrCodeDecoderCli.parseArgs(new String[]{"--unknown", "value"}));
    }

    @Test
    void testParseArgsEmptyData() {
        assertThrows(QrCodeDecoderCli.CliArgumentException.class,
                () -> QrCodeDecoderCli.parseArgs(new String[]{"--mode", "mpm", "--data", ""}));
    }

    @Test
    void testDecodeMpm() throws Exception {
        Object result = QrCodeDecoderCli.decode(
                new QrCodeDecoderCli.CliOptions("mpm", "00020101021102160004hoge0104abcd520441115303156540523.725502015603500570155802CN5914BEST TRANSPORT6007BEIJING6304A13A"));
        assertThat(result, instanceOf(MerchantPresentedMode.class));
    }

    @Test
    void testDecodeCpm() throws Exception {
        Object result = QrCodeDecoderCli.decode(
                new QrCodeDecoderCli.CliOptions("cpm", "hQVDUFYwMWEaTwegAAAAVVVVVw8SNFZ4kBI0WNGRIgESNF8="));
        assertThat(result, instanceOf(ConsumerPresentedMode.class));
    }
}
