package com.mojang.renderpearl.util.dx;

/* loaded from: client (1).jar:com/mojang/renderpearl/util/dx/DXUtils.class */
public class DXUtils {
    public static boolean failure(final int hresult) {
        return hresult < 0;
    }

    public static void crashIfFailure(final int hresult) {
        if (failure(hresult)) {
            throw new IllegalStateException("HRESULT failure " + hresultString(hresult));
        }
    }

    private static String hresultString(final int hresult) {
        switch (hresult) {
            case DXConst.DXGI_ERROR_INVALID_CALL /* -2005270527 */:
                return "DXGI_ERROR_INVALID_CALL";
            case DXConst.DXGI_ERROR_NOT_FOUND /* -2005270526 */:
                return "DXGI_ERROR_NOT_FOUND";
            case DXConst.DXGI_ERROR_MORE_DATA /* -2005270525 */:
                return "DXGI_ERROR_MORE_DATA";
            case DXConst.DXGI_ERROR_UNSUPPORTED /* -2005270524 */:
                return "DXGI_ERROR_UNSUPPORTED";
            case DXConst.DXGI_ERROR_DEVICE_REMOVED /* -2005270523 */:
                return "DXGI_ERROR_DEVICE_REMOVED";
            case DXConst.DXGI_ERROR_DEVICE_HUNG /* -2005270522 */:
                return "DXGI_ERROR_DEVICE_HUNG";
            case DXConst.DXGI_ERROR_DEVICE_RESET /* -2005270521 */:
                return "DXGI_ERROR_DEVICE_RESET";
            case DXConst.DXGI_ERROR_WAS_STILL_DRAWING /* -2005270518 */:
                return "DXGI_ERROR_WAS_STILL_DRAWING";
            case DXConst.DXGI_ERROR_FRAME_STATISTICS_DISJOINT /* -2005270517 */:
                return "DXGI_ERROR_FRAME_STATISTICS_DISJOINT";
            case DXConst.DXGI_ERROR_GRAPHICS_VIDPN_SOURCE_IN_USE /* -2005270516 */:
                return "DXGI_ERROR_GRAPHICS_VIDPN_SOURCE_IN_USE";
            case DXConst.DXGI_ERROR_DRIVER_INTERNAL_ERROR /* -2005270496 */:
                return "DXGI_ERROR_DRIVER_INTERNAL_ERROR";
            case DXConst.DXGI_ERROR_NONEXCLUSIVE /* -2005270495 */:
                return "DXGI_ERROR_NONEXCLUSIVE";
            case DXConst.DXGI_ERROR_NOT_CURRENTLY_AVAILABLE /* -2005270494 */:
                return "DXGI_ERROR_NOT_CURRENTLY_AVAILABLE";
            case DXConst.DXGI_ERROR_REMOTE_CLIENT_DISCONNECTED /* -2005270493 */:
                return "DXGI_ERROR_REMOTE_CLIENT_DISCONNECTED";
            case DXConst.DXGI_ERROR_REMOTE_OUTOFMEMORY /* -2005270492 */:
                return "DXGI_ERROR_REMOTE_OUTOFMEMORY";
            case DXConst.DXGI_ERROR_MODE_CHANGE_IN_PROGRESS /* -2005270491 */:
                return "DXGI_ERROR_MODE_CHANGE_IN_PROGRESS";
            case DXConst.DXGI_ERROR_ACCESS_LOST /* -2005270490 */:
                return "DXGI_ERROR_ACCESS_LOST";
            case DXConst.DXGI_ERROR_WAIT_TIMEOUT /* -2005270489 */:
                return "DXGI_ERROR_WAIT_TIMEOUT";
            case DXConst.DXGI_ERROR_SESSION_DISCONNECTED /* -2005270488 */:
                return "DXGI_ERROR_SESSION_DISCONNECTED";
            case DXConst.DXGI_ERROR_RESTRICT_TO_OUTPUT_STALE /* -2005270487 */:
                return "DXGI_ERROR_RESTRICT_TO_OUTPUT_STALE";
            case DXConst.DXGI_ERROR_CANNOT_PROTECT_CONTENT /* -2005270486 */:
                return "DXGI_ERROR_CANNOT_PROTECT_CONTENT";
            case DXConst.DXGI_ERROR_ACCESS_DENIED /* -2005270485 */:
                return "DXGI_ERROR_ACCESS_DENIED";
            case DXConst.DXGI_ERROR_NAME_ALREADY_EXISTS /* -2005270484 */:
                return "DXGI_ERROR_NAME_ALREADY_EXISTS";
            case DXConst.DXGI_ERROR_SDK_COMPONENT_MISSING /* -2005270483 */:
                return "DXGI_ERROR_SDK_COMPONENT_MISSING";
            case DXConst.DXGI_ERROR_NOT_CURRENT /* -2005270482 */:
                return "DXGI_ERROR_NOT_CURRENT";
            case DXConst.DXGI_ERROR_HW_PROTECTION_OUTOFMEMORY /* -2005270480 */:
                return "DXGI_ERROR_HW_PROTECTION_OUTOFMEMORY";
            case DXConst.DXGI_ERROR_DYNAMIC_CODE_POLICY_VIOLATION /* -2005270479 */:
                return "DXGI_ERROR_DYNAMIC_CODE_POLICY_VIOLATION";
            case DXConst.DXGI_ERROR_NON_COMPOSITED_UI /* -2005270478 */:
                return "DXGI_ERROR_NON_COMPOSITED_UI";
            case DXConst.DXGI_ERROR_CACHE_CORRUPT /* -2005270477 */:
                return "DXGI_ERROR_CACHE_CORRUPT";
            case DXConst.DXGI_ERROR_CACHE_FULL /* -2005270476 */:
                return "DXGI_ERROR_CACHE_FULL";
            case DXConst.DXGI_ERROR_CACHE_HASH_COLLISION /* -2005270475 */:
                return "DXGI_ERROR_CACHE_HASH_COLLISION";
            case DXConst.DXGI_ERROR_ALREADY_EXISTS /* -2005270474 */:
                return "DXGI_ERROR_ALREADY_EXISTS";
            case DXConst.DXGI_ERROR_MPO_UNPINNED /* -2005270428 */:
                return "DXGI_ERROR_MPO_UNPINNED";
            case DXConst.DXGI_ERROR_SETDISPLAYMODE_REQUIRED /* -2005270427 */:
                return "DXGI_ERROR_SETDISPLAYMODE_REQUIRED";
            case DXConst.DXCORE_ERROR_EVENT_NOT_UNREGISTERED /* -2004877311 */:
                return "DXCORE_ERROR_EVENT_NOT_UNREGISTERED";
            case DXConst.PRESENTATION_ERROR_LOST /* -2004811775 */:
                return "PRESENTATION_ERROR_LOST";
            case DXConst.DXGI_STATUS_UNOCCLUDED /* 142213129 */:
                return "DXGI_STATUS_UNOCCLUDED";
            case DXConst.DXGI_STATUS_DDA_WAS_STILL_DRAWING /* 142213130 */:
                return "DXGI_STATUS_DDA_WAS_STILL_DRAWING";
            case DXConst.DXGI_STATUS_PRESENT_REQUIRED /* 142213167 */:
                return "DXGI_STATUS_PRESENT_REQUIRED";
            default:
                return "Unknown(" + Integer.toHexString(hresult) + ")";
        }
    }
}
