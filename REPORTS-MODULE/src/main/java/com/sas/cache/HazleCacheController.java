package com.sas.cache;

import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.config.ConfigProvider;
import org.json.simple.JSONArray;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import com.sas.dto.CustomerDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HazleCacheController {
	public static HazleCacheController HazleCacheController = null;
	private HazelcastInstance hz = null;

	public static HazleCacheController getInstance() {
		if (HazleCacheController == null) {
			HazleCacheController = new HazleCacheController();

		}
		return HazleCacheController;
	}

	public HazelcastInstance getHz() {
		if (hz == null) {
			ClientConfig clientConfig = new ClientConfig();
			clientConfig.setClusterName(ConfigProvider.getConfig().getValue("config.app.hazel.cluster", String.class));
			List<String> hazelAddress = List
					.of(ConfigProvider.getConfig().getValue("config.app.hazel.address", String.class).split(","));
			hazelAddress.stream().forEach(address -> {
				clientConfig.getNetworkConfig().addAddress(address);
			});

			hz = HazelcastClient.newHazelcastClient(clientConfig);
		}
		return hz;
	}

	private Map<String, String> userEncKeyMap = getHz().getMap("userEncKeyMap");
	private Map<String, CustomerDTO> userKeyMap = getHz().getMap("userKeyMap");
	private Map<String, String> poaStatus = getHz().getMap("poaStatus");
	private Map<String, JSONArray> holdingsData = getHz().getMap("holdingsData");
	private Map<String, String> userOmsType = getHz().getMap("userOmsType");

}
