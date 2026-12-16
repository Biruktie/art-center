import Link from "next/link";

export function Footer() {
  return (
    <footer className="mt-24 border-t rule">
      <div className="mx-auto max-w-[1440px] px-5 md:px-10 pt-16 pb-10">
        <div className="grid grid-cols-2 md:grid-cols-12 gap-10 text-sm">
          <div className="col-span-2 md:col-span-5">
            <p className="font-display text-3xl md:text-4xl leading-tight max-w-md">
              A home for <em className="text-accent">Ethiopian</em> and contemporary art, online
              and in the room.
            </p>
          </div>

          <div className="md:col-span-2 md:col-start-7">
            <p className="label opacity-50 mb-4">Collect</p>
            <ul className="space-y-2.5">
              <li>
                <Link className="ulink" href="/explore">
                  Discover art
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/auctions">
                  Live auctions
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/exhibitions">
                  Exhibitions
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/exhibitions/ex1/room">
                  3D room
                </Link>
              </li>
            </ul>
          </div>

          <div className="md:col-span-2">
            <p className="label opacity-50 mb-4">Create</p>
            <ul className="space-y-2.5">
              <li>
                <Link className="ulink" href="/apply">
                  Become an artist
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/studio">
                  Template studio
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/dashboard">
                  Dashboard
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/messages">
                  Commissions
                </Link>
              </li>
            </ul>
          </div>

          <div className="md:col-span-2">
            <p className="label opacity-50 mb-4">Account</p>
            <ul className="space-y-2.5">
              <li>
                <Link className="ulink" href="/login">
                  Log in
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/signup">
                  Join
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/feed">
                  Your feed
                </Link>
              </li>
              <li>
                <Link className="ulink" href="/artists/selam">
                  Sample profile
                </Link>
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-14 pt-6 border-t rule flex flex-wrap justify-between gap-4 text-xs opacity-60">
          <span>© 2026 ArtCenter · AAU SiTE</span>
          <span>
            Payments and shipping happen outside ArtCenter and are self-reported by both parties.
          </span>
        </div>
      </div>
    </footer>
  );
}
