package eu.siacs.conversations.utils;

import com.google.common.net.InetAddresses;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;
import org.minidns.dnsname.DnsName;

public class ResolverTest {

    private static final DnsName HOST = DnsName.from("xmpp.example.org");
    private static final InetAddress V4 = InetAddresses.forString("192.0.2.10");
    private static final InetAddress V6 = InetAddresses.forString("2001:db8::10");

    // the order resolve() gives a server without SRV records: direct TLS first, IPv4 first
    private static List<Resolver.Result> resolved() {
        return new ArrayList<>(
                List.of(
                        Resolver.Result.createDefault(HOST, V4, 5223),
                        Resolver.Result.createDefault(HOST, V6, 5223),
                        Resolver.Result.createDefault(HOST, V4, 5222),
                        Resolver.Result.createDefault(HOST, V6, 5222)));
    }

    @Test
    public void lastWorkingAddressIsTriedFirst() {
        final var results = resolved();
        final var lastWorking = Resolver.Result.createDefault(HOST, V4, 5222);

        Resolver.tryFirst(results, lastWorking);

        Assert.assertEquals(
                List.of(
                        Resolver.Result.createDefault(HOST, V4, 5222),
                        Resolver.Result.createDefault(HOST, V4, 5223),
                        Resolver.Result.createDefault(HOST, V6, 5223),
                        Resolver.Result.createDefault(HOST, V6, 5222)),
                results);
    }

    @Test
    public void lastWorkingAddressNoLongerResolvedIsStillTriedFirst() {
        final var results = resolved();
        final var moved =
                Resolver.Result.createDefault(HOST, InetAddresses.forString("192.0.2.99"), 5222);

        Resolver.tryFirst(results, moved);

        Assert.assertEquals(5, results.size());
        Assert.assertEquals(moved, results.get(0));
        Assert.assertEquals(resolved(), results.subList(1, 5));
    }
}
