TARGET := iphone:clang:6.0:5.0
ARCHS := armv7
THEOS_PACKAGE_SCHEME := rootless

include $(THEOS)/makefiles/common.mk

TWEAK_NAME = RetroHUD
RetroHUD_FILES = Tweak.xm
RetroHUD_FRAMEWORKS = UIKit
RetroHUD_PRIVATE_FRAMEWORKS = SpringBoardServices
RetroHUD_CFLAGS = -fobjc-arc

include $(THEOS_MAKE_PATH)/tweak.mk