#import <UIKit/UIKit.h>
#import <QuartzCore/QuartzCore.h>
#import <objc/runtime.h>

@interface RHPanel : UIView {
    UILabel *_titleLabel;
    UILabel *_batteryLabel;
    UILabel *_uptimeLabel;
}
- (void)refreshValues;
@end

@implementation RHPanel

- (id)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        self.backgroundColor = [UIColor colorWithWhite:0.08 alpha:0.96];
        self.layer.cornerRadius = 9.0;
        self.layer.borderColor = [[UIColor colorWithWhite:0.35 alpha:1.0] CGColor];
        self.layer.borderWidth = 1.0;

        _titleLabel = [[UILabel alloc] initWithFrame:CGRectMake(14, 8, frame.size.width - 28, 22)];
        _titleLabel.text = @"RETROHUD";
        _titleLabel.textColor = [UIColor colorWithRed:0.35 green:0.72 blue:1.0 alpha:1.0];
        _titleLabel.font = [UIFont boldSystemFontOfSize:12];
        _titleLabel.backgroundColor = [UIColor clearColor];
        [self addSubview:_titleLabel];

        _batteryLabel = [[UILabel alloc] initWithFrame:CGRectMake(14, 34, frame.size.width - 28, 22)];
        _batteryLabel.textColor = [UIColor whiteColor];
        _batteryLabel.font = [UIFont systemFontOfSize:14];
        _batteryLabel.backgroundColor = [UIColor clearColor];
        [self addSubview:_batteryLabel];

        _uptimeLabel = [[UILabel alloc] initWithFrame:CGRectMake(14, 58, frame.size.width - 28, 22)];
        _uptimeLabel.textColor = [UIColor colorWithWhite:0.78 alpha:1.0];
        _uptimeLabel.font = [UIFont systemFontOfSize:12];
        _uptimeLabel.backgroundColor = [UIColor clearColor];
        [self addSubview:_uptimeLabel];
        [self refreshValues];
    }
    return self;
}

- (void)refreshValues {
    UIDevice *device = [UIDevice currentDevice];
    device.batteryMonitoringEnabled = YES;
    float level = device.batteryLevel;
    if (level < 0.0f) {
        _batteryLabel.text = @"Battery: unavailable";
    } else {
        _batteryLabel.text = [NSString stringWithFormat:@"Battery: %d%%", (int)(level * 100.0f)];
    }

    NSTimeInterval uptime = [[NSProcessInfo processInfo] systemUptime];
    NSUInteger hours = (NSUInteger)(uptime / 3600.0);
    NSUInteger minutes = ((NSUInteger)(uptime / 60.0)) % 60;
    _uptimeLabel.text = [NSString stringWithFormat:@"Uptime: %lu h %lu min",
                         (unsigned long)hours, (unsigned long)minutes];
}

- (void)dealloc {
    [_titleLabel release];
    [_batteryLabel release];
    [_uptimeLabel release];
    [super dealloc];
}
@end

static RHPanel *RHSharedPanel = nil;
static BOOL RHVisible = NO;
static char RHGestureInstalledKey;

static void RHRefreshAndToggle(void) {
    UIApplication *app = [UIApplication sharedApplication];
    UIWindow *window = [app keyWindow];
    if (!window) return;

    if (!RHSharedPanel) {
        CGRect bounds = [[UIScreen mainScreen] bounds];
        RHSharedPanel = [[RHPanel alloc] initWithFrame:CGRectMake(12, 24, bounds.size.width - 24, 90)];
        RHSharedPanel.alpha = 0.0;
        RHSharedPanel.userInteractionEnabled = NO;
    }

    [RHSharedPanel refreshValues];
    if (RHSharedPanel.superview != window) {
        [RHSharedPanel removeFromSuperview];
        [window addSubview:RHSharedPanel];
    }

    RHVisible = !RHVisible;
    [UIView beginAnimations:@"RetroHUD" context:NULL];
    [UIView setAnimationDuration:0.18];
    RHSharedPanel.alpha = RHVisible ? 1.0 : 0.0;
    [UIView commitAnimations];
}

%hook UIStatusBar

- (void)layoutSubviews {
    %orig;

    NSNumber *installed = (NSNumber *)objc_getAssociatedObject(self, &RHGestureInstalledKey);
    if (!installed || ![installed boolValue]) {
        UILongPressGestureRecognizer *gesture =
            [[[UILongPressGestureRecognizer alloc] initWithTarget:self
                                                           action:@selector(rh_retroHUDLongPress:)] autorelease];
        gesture.minimumPressDuration = 0.65;
        [self addGestureRecognizer:gesture];
        objc_setAssociatedObject(self, &RHGestureInstalledKey, [NSNumber numberWithBool:YES],
                                 OBJC_ASSOCIATION_RETAIN_NONATOMIC);
    }
}

%new
- (void)rh_retroHUDLongPress:(UILongPressGestureRecognizer *)gesture {
    if (gesture.state == UIGestureRecognizerStateBegan) {
        RHRefreshAndToggle();
    }
}

%end