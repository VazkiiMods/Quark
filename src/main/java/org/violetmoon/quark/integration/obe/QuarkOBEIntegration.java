package org.violetmoon.quark.integration.obe;

import fr.madu59.obe.client.api.registry.RegistryApi;
import org.violetmoon.quark.content.building.module.VariantChestsModule;

public class QuarkOBEIntegration {

    //OBE itself is adding the variant chest textures to the blocks atlas.
    //OBE's own Lootr integration also handles our variant chests under Lootr
    public static void init(){
        RegistryApi.registerBlockEntityType("chest", VariantChestsModule.chestTEType);
        RegistryApi.registerBlockEntityType("chest", VariantChestsModule.trappedChestTEType);
    }
}
