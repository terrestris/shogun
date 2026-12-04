/* SHOGun, https://terrestris.github.io/shogun/
 *
 * Copyright © 2026-present terrestris GmbH & Co. KG
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0.txt
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.terrestris.shogun.lib.model.jsonb.layer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import de.terrestris.shogun.lib.enumeration.MapboxRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultLayerClientConfigTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldSerializeAndDeserializeOlRenderer() throws JsonProcessingException {
        assertRendererRoundTrip(MapboxRenderer.OL, "ol");
    }

    @Test
    void shouldSerializeAndDeserializeMaplibreRenderer() throws JsonProcessingException {
        assertRendererRoundTrip(MapboxRenderer.MAPLIBRE, "maplibre");
    }

    private void assertRendererRoundTrip(MapboxRenderer renderer, String expectedValue) throws JsonProcessingException {
        DefaultLayerClientConfig config = new DefaultLayerClientConfig();
        config.setMapboxRenderer(renderer);

        String json = objectMapper.writeValueAsString(config);
        DefaultLayerClientConfig deserialized = objectMapper.readValue(json, DefaultLayerClientConfig.class);

        assertEquals(expectedValue, objectMapper.readTree(json).get("mapboxRenderer").asText());
        assertEquals(renderer, deserialized.getMapboxRenderer());
    }

    @Test
    void shouldOmitUnsetMapboxRenderer() throws JsonProcessingException {
        DefaultLayerClientConfig config = new DefaultLayerClientConfig();

        assertNull(config.getMapboxRenderer());
        assertFalse(objectMapper.readTree(objectMapper.writeValueAsString(config)).has("mapboxRenderer"));
    }

    @Test
    void shouldAllowMissingMapboxRenderer() throws JsonProcessingException {
        DefaultLayerClientConfig config = objectMapper.readValue("{}", DefaultLayerClientConfig.class);

        assertNull(config.getMapboxRenderer());
    }

    @Test
    void shouldAllowNullMapboxRenderer() throws JsonProcessingException {
        DefaultLayerClientConfig config = objectMapper.readValue(
            "{\"mapboxRenderer\":null}", DefaultLayerClientConfig.class);

        assertNull(config.getMapboxRenderer());
    }

    @Test
    void shouldRejectUnknownMapboxRenderer() {
        assertThrows(InvalidFormatException.class, () -> objectMapper.readValue(
            "{\"mapboxRenderer\":\"unknown\"}", DefaultLayerClientConfig.class));
    }
}
