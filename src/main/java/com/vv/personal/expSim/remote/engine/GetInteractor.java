package com.vv.personal.expSim.remote.engine;

import static com.vv.personal.expSim.remote.Constants.REQUEST_GET;

/**
 * @author Vivek
 * @updated 2026-06-05
 * @since 13/03/21
 */
public class GetInteractor extends Interactor {

    public GetInteractor(
            String host,
            String controllerBasePath,
            String endpoint,
            int requestTimeout,
            String... requestParams) {
        super(host, controllerBasePath, endpoint, REQUEST_GET, requestTimeout, requestParams);
    }
}
