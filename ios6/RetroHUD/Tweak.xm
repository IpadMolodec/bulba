#import <UIKit/UIKit.h>
#import <mach/mach.h>
#import <sys/sysctl.h>

@interface RHPanel : UIView
@property(nonatomic, retain) UILabel *titleLabel;
@property(nonatomic, retain) UILabel *batteryLabel;
@property(nonatomic, retain) UILabel *uptimeLabel;
@end

@implementation RHPanel

- (id)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (!self) return nil;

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
    return self;
}

- (void)refreshValues {
    UIDevice *device = [UIDevice currentDevice];
    device.batteryMonitoringEnabled = YES;
    float level = device.batteryLevel;
    NSString *battery = (level < 0.0) ? @"Battery: unavailable" :
        [NSString stringWithFormat:@"Battery: %d%%", (int)(level * 100.0)];
    _batteryLabel.text = battery;

    NSTimeInterval seconds = [NSProcessInfo processInfo].systemUptime;
    NSUInteger hours = (NSUInteger)(seconds / 3600.0);
    NSUInteger minutes = ((NSUInteger)(seconds / 60.0)) % 60;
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

static void RHRefreshAndToggle(void) {
    if (!RHSharedPanel) {
        CGRect bounds = [[UIScreen mainScreen] bounds];
        RHSharedPanel = [[RHPanel alloc] initWithFrame:CGRectMake(12, 24, bounds.size.width - 24, 90)];
        RHSharedPanel.alpha = 0.0;
        RHSharedPanel.userInteractionEnabled = NO;
    }
    [RHSharedPanel refreshValues];

    UIWindow *targetWindow = nil;
    for (UIWindow *window in [[UIApplication sharedApplication] windows]) {
        NSString *className = NSStringFromClass([window class]);
        if ([className rangeOfString:@"StatusBar"].location == NSNotFound) {
            if (window == [[UIApplication sharedApplication] keyWindow]) {
                targetWindow = window;
                break;
            }
        }
    }
    if (!targetWindow) targetWindow = [[UIApplication sharedApplication] keyWindow];
    if (!targetWindow) return;

    if (!RHSharedPanel.superview) [targetWindow addSubview:RHSharedPanel];
    RHVisible = !RHVisible;
    [UIView beginAnimations:@"RetroHUD" context:NULL];
    [UIView setAnimationDuration:0.18];
    RHSharedPanel.alpha = RHVisible ? 1.0 : 0.0;
    [UIView commitAnimations];
}

%hook SpringBoard
- (void)applicationDidFinishLaunching:(id)application {
    %orig;
    dispatch_async(dispatch_get_main_queue(), ^{
        UIApplication *app = [UIApplication sharedApplication];
        for (UIWindow *window in [app windows]) {
            NSString *name = NSStringFromClass([window class]);
            if ([name rangeOfString:@"StatusBar"].location != NSNotFound) {
                UILongPressGestureRecognizer *gesture =
                    [[[UILongPressGestureRecognizer alloc] initWithTarget:
                      [NSClassFromString(@"SpringBoard") sharedApplication]
                      action:@selector(rh_statusBarLongPressed:)] autorelease];
                gesture.minimumPressDuration = 0.65;
                [window addGestureRecognizer:gesture];
                break;
            }
        }
    });
}
%new
- (void)rh_statusBarLongPressed:(UILongPressGestureRecognizer *)gesture {
    if (gesture.state == UIGestureRecognizerStateBegan) RHRefreshAndToggle();
}
%end