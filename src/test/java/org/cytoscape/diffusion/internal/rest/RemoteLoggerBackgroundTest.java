package org.cytoscape.diffusion.internal.rest;

import static org.junit.Assert.assertTrue;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Test;

public class RemoteLoggerBackgroundTest {

	@After
	public void tearDown() {
		RemoteLogger.setEnabled(false);
		RemoteLogger.resetDefaultLogger();
	}

	/** The default logger is the one the REST endpoints use. */
	@Test
	public void silentServerDoesNotDelayTheCaller() throws Exception {
		// Accepts connections but never answers
		try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
			final RemoteLogger logger = RemoteLogger.getDefaultLogger();
			logger.setSyslogServerHostname("127.0.0.1");
			logger.setSenderAddressServiceHostname("127.0.0.1:" + server.getLocalPort());
			RemoteLogger.setEnabled(true);

			final long start = System.nanoTime();
			for (int i = 0; i < 300; i++)
				logger.logResourceResponse("POST", "path", 200);
			final long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
			assertTrue("took " + millis + " ms", millis < 2000);

			server.setSoTimeout(5000);
			server.accept().close(); // the lookup did happen, in the background
		}
	}
}
